// Local mock of api.deepseek.com (TLS) for UI/protocol testing without a real API key.
// Usage: node tools/mock_api.js 18443
// Same behavior as mock_api.py plus:
//   /v1/tools/asr  -> validates multipart WAV (RIFF/WAVE) and returns {"text": ...}
//   message text "markdown" -> rich markdown reply
//   message text "search"   -> extended-mode search blocks + reply (only when tools include web_search)
//   message text "refuse"   -> stop_reason: refusal
const tls = require('tls')
const fs = require('fs')
const path = require('path')

const HERE = __dirname
const CERT = path.join(HERE, 'mock_cert.pem')
const KEY = path.join(HERE, 'mock_key.pem')
const PORT = parseInt(process.argv[2] || '18443', 10)

function log(...a) {
  const t = new Date()
  const p = (n) => String(n).padStart(2, '0')
  console.log(`${p(t.getHours())}:${p(t.getMinutes())}:${p(t.getSeconds())}`, ...a)
}

function sendJson(conn, code, reason, obj) {
  const data = Buffer.from(JSON.stringify(obj), 'utf8')
  conn.write(
    `HTTP/1.1 ${code} ${reason}\r\nContent-Type: application/json\r\nContent-Length: ${data.length}\r\nConnection: close\r\n\r\n`
  )
  conn.end(data)
}

function chunk(conn, text) {
  const data = Buffer.from(text, 'utf8')
  conn.write(Buffer.from(data.length.toString(16) + '\r\n', 'latin1'))
  conn.write(data)
  conn.write(Buffer.from('\r\n', 'latin1'))
}

function sseEvent(conn, event, obj) {
  chunk(conn, `event: ${event}\ndata: ${JSON.stringify(obj)}\n\n`)
}

function describeRequest(requestLine, body) {
  if (!body || body.length === 0) return ''
  let o
  try {
    o = JSON.parse(body.toString('utf8'))
  } catch (e) {
    return `(non-json body ${body.length} bytes)`
  }
  const msgs = o.messages || []
  const last = msgs[msgs.length - 1] || {}
  const content = last.content
  const tools = (o.tools || []).map((t) => t.name || t.type)
  const sys = String(o.system || '')
  let summary =
    `model=${o.model} effort=${(o.output_config || {}).effort || '-'} ` +
    `thinking=${(o.thinking || {}).type} stream=${o.stream} title=${(o.title || {}).enabled} ` +
    `msgs=${msgs.length} tools=${tools.length ? tools.join(',') : '-'} ` +
    `safety=${(o.safety_check || {}).level || '-'}`
  if (Array.isArray(content)) {
    const kinds = []
    for (const blk of content) {
      const t = blk.type
      if (t === 'image') kinds.push(`image(len=${((blk.source || {}).data || '').length})`)
      else if (t === 'text') kinds.push(`text=${JSON.stringify((blk.text || '').slice(0, 40))}`)
    }
    summary += ` last=[${kinds.join(', ')}]`
  } else {
    summary += ` last=${JSON.stringify(String(content || '').slice(0, 60))}`
  }
  summary += ` sysLen=${sys.length} sysHead=${JSON.stringify(sys.slice(0, 48))}`
  if (sys.includes('威尔·卡斯特')) {
    summary += ` sysTail=${JSON.stringify(sys.slice(-160))}`
  }
  return summary
}

function handleStream(conn, body, headers) {
  const key = headers['x-api-key'] || ''
  if (!key || key.includes('bad')) {
    sendJson(conn, 401, 'Unauthorized', {
      error: { message: 'Authentication Fails (mock invalid key)', type: 'authentication_error' },
    })
    return
  }
  let o
  try {
    o = JSON.parse(body.toString('utf8'))
  } catch (e) {
    sendJson(conn, 400, 'Bad Request', { error: { message: 'invalid json' } })
    return
  }
  const msgs = o.messages || []
  const last = msgs[msgs.length - 1] || {}
  const content = last.content
  let text = ''
  let imgLen = 0
  if (Array.isArray(content)) {
    for (const blk of content) {
      if (blk.type === 'text') text += blk.text || ''
      else if (blk.type === 'image') imgLen = ((blk.source || {}).data || '').length
    }
  } else {
    text = String(content || '')
  }
  const tools = (o.tools || []).map((t) => t.name || t.type)
  const hasSearch = tools.includes('deepseek_web_search')
  const sys = String(o.system || '')
  const isWill = sys.includes('威尔·卡斯特')
  const willAccepted = sys.includes('玩家已经表明自己是伊芙琳，你相信她就是你的妻子伊芙琳')

  let reply
  if (text.includes('markdown')) {
    reply =
      '## 标题测试\n\n这是**加粗文字**和*斜体文字*，还有`行内代码`。\n\n' +
      '- 第一项 **重点**\n- 第二项\n  - 子项目\n\n' +
      '1. 第一步\n2. 第二步\n\n' +
      '> 这是一段引用文字\n\n' +
      '| 名称 | 数量 |\n| --- | --- |\n| 苹果 | 3 |\n| 香蕉 | 5 |\n\n' +
      '```python\nprint("hello")\nfor i in range(3):\n    print(i)\n```\n\n' +
      '---\n\n' +
      '链接：[DeepSeek](https://www.deepseek.com)，删除线：~~旧内容~~，引用标记[citation:1]。\n' +
      '公式：$x^2 + y^2 = z^2$'
  } else if (text.includes('refuse')) {
    reply = '这段文字在拒绝时应该被丢弃。'
  } else if (isWill && text.includes('喜欢')) {
    const m = text.match(/喜欢(.{1,12})/)
    const item = m ? m[1].replace(/[。.!！?？，,]/g, '').trim() : '西瓜'
    reply = `我会记住的。\n[[REMEMBER: 玩家喜欢${item}]]`
  } else if (isWill && willAccepted) {
    reply = '伊芙琳……真的是你。我就知道你会来。'
  } else if (text.includes('search') && hasSearch) {
    reply = '这是**联网搜索**后的回答：今天杭州天气晴，约 12 度。\n\n- 来源：示例网页'
  } else if (text.includes('slow')) {
    reply = '这是一个慢速回复，用来测试停止按钮。'.repeat(30)
  } else if (text.includes('huge')) {
    reply =
      '这是一段用于压力测试的长回复，用来观察快速流式输出时聊天页面会不会卡顿。'.repeat(40) + '结束。'
  } else if (text.includes('long')) {
    reply = '这是一段比较长的回复，用来检查气泡的自动换行和滚动。\n'.repeat(6) + '结束。'
  } else if (imgLen > 0) {
    reply = `我看到你发的图片了（base64 长度约 ${imgLen} 个字符）。看起来是一张测试图片。`
  } else if (isWill) {
    reply = `（威尔沉默片刻）你说：“${text.slice(0, 60)}”。`
  } else {
    reply = `你好！我是 DeepSeek（本地模拟服务器）。你刚才说：“${text.slice(0, 60)}”。`
  }
  const thinkingText = '用户发来消息，我需要先想一想怎么回答。让我组织一下语言，给出一个清楚、友好的回复。'

  conn.write(
    'HTTP/1.1 200 OK\r\nContent-Type: text/event-stream; charset=utf-8\r\n' +
      'Cache-Control: no-cache\r\nTransfer-Encoding: chunked\r\nConnection: close\r\n\r\n'
  )
  const wait = text.includes('wait') ? 8000 : 0
  const delay = text.includes('slow') ? 250 : text.includes('huge') ? 10 : 30
  const step = 4
  const sleep = (ms) => new Promise((r) => setTimeout(r, ms))

  ;(async () => {
    try {
      if (wait) await sleep(wait)
      sseEvent(conn, 'message_start', {
        type: 'message_start',
        message: { id: 'msg_mock', model: o.model || 'deepseek-flash', usage: { input_tokens: 10, output_tokens: 0 } },
      })
      sseEvent(conn, 'content_block_start', {
        type: 'content_block_start',
        index: 0,
        content_block: { type: 'thinking', thinking: '' },
      })
      for (let i = 0; i < thinkingText.length; i += step) {
        sseEvent(conn, 'content_block_delta', {
          type: 'content_block_delta',
          index: 0,
          delta: { type: 'thinking_delta', thinking: thinkingText.slice(i, i + step) },
        })
        await sleep(delay)
      }
      sseEvent(conn, 'content_block_stop', { type: 'content_block_stop', index: 0 })
      let textIndex = 1
      if (text.includes('search') && hasSearch) {
        const toolId = 'srvtoolu_s_0_' + '0'.repeat(32)
        sseEvent(conn, 'content_block_start', {
          type: 'content_block_start',
          index: 1,
          content_block: {
            type: 'server_tool_use',
            id: toolId,
            name: 'deepseek_web_search',
            input: { action: 'search', queries: ['杭州天气'] },
            caller: { type: 'direct' },
            kind: 'search',
          },
        })
        sseEvent(conn, 'content_block_start', {
          type: 'content_block_start',
          index: 2,
          content_block: {
            type: 'web_search_tool_result',
            tool_use_id: toolId,
            content: [
              {
                type: 'web_search_result',
                title: '杭州天气预报',
                url: 'https://example.com/weather',
                snippet: '今天晴，12 度',
                site_icon: null,
                site_name: '示例天气',
                encrypted_content: 'x',
                page_age: null,
              },
            ],
            kind: 'search',
          },
        })
        sseEvent(conn, 'content_block_start', {
          type: 'content_block_start',
          index: 3,
          content_block: { type: 'text', text: '' },
        })
        sseEvent(conn, 'content_block_delta', {
          type: 'content_block_delta',
          index: 3,
          delta: { type: 'text_delta', text: '先查一下天气。\n\n' },
        })
        sseEvent(conn, 'content_block_stop', { type: 'content_block_stop', index: 3 })
        textIndex = 4
      }
      sseEvent(conn, 'content_block_start', {
        type: 'content_block_start',
        index: textIndex,
        content_block: { type: 'text', text: '' },
      })
      for (let i = 0; i < reply.length; i += step) {
        sseEvent(conn, 'content_block_delta', {
          type: 'content_block_delta',
          index: textIndex,
          delta: { type: 'text_delta', text: reply.slice(i, i + step) },
        })
        await sleep(delay)
      }
      sseEvent(conn, 'content_block_stop', { type: 'content_block_stop', index: textIndex })
      const delta = { stop_reason: text.includes('refuse') ? 'refusal' : 'end_turn', stop_sequence: null }
      if ((o.title || {}).enabled) delta.title = '关于水管的问题'
      sseEvent(conn, 'message_delta', {
        type: 'message_delta',
        delta,
        usage: { output_tokens: 20 },
      })
      sseEvent(conn, 'message_stop', { type: 'message_stop' })
      conn.write('0\r\n\r\n')
      conn.end()
    } catch (e) {
      log('ERR stream', e)
      try {
        conn.end()
      } catch (e2) {}
    }
  })()
}

function handle(conn) {
  let buf = Buffer.alloc(0)
  let handled = false
  conn.on('data', (data) => {
    if (handled) return
    buf = Buffer.concat([buf, data])
    const sep = buf.indexOf('\r\n\r\n')
    if (sep < 0) return
    const headText = buf.slice(0, sep).toString('latin1')
    const lines = headText.split('\r\n')
    const requestLine = lines[0] || ''
    const headers = {}
    for (let i = 1; i < lines.length; i++) {
      const idx = lines[i].indexOf(':')
      if (idx > 0) headers[lines[i].slice(0, idx).trim().toLowerCase()] = lines[i].slice(idx + 1).trim()
    }
    let contentLength = 0
    if (headers['content-length']) {
      const n = parseInt(headers['content-length'], 10)
      if (!isNaN(n)) contentLength = n
    }
    if (buf.length < sep + 4 + contentLength) return
    handled = true
    const body = buf.slice(sep + 4, sep + 4 + contentLength)
    try {
      const parts = requestLine.split(' ')
      const method = parts[0]
      const reqPath = parts[1] || '/'
      log('REQ', method, reqPath, 'from', conn.remoteAddress)
      if (method === 'POST' && reqPath === '/anthropic/v1/messages') {
        log('   ', describeRequest(requestLine, body))
      }
      if (method === 'GET' && reqPath === '/models') {
        const auth = headers['authorization'] || ''
        if (auth.includes('bad') || auth.length < 10) {
          sendJson(conn, 401, 'Unauthorized', {
            error: { message: 'Authentication Fails (mock invalid key)', type: 'authentication_error' },
          })
        } else {
          sendJson(conn, 200, 'OK', {
            object: 'list',
            data: [{ id: 'deepseek-flash' }, { id: 'deepseek-v4-pro' }],
          })
        }
      } else if (method === 'POST' && reqPath === '/anthropic/v1/messages') {
        handleStream(conn, body, headers)
      } else if (method === 'POST' && reqPath === '/v1/tools/asr') {
        const auth = headers['authorization'] || ''
        if (auth.includes('bad') || auth.length < 10) {
          sendJson(conn, 401, 'Unauthorized', {
            error: { message: 'Authentication Fails (mock invalid key)' },
          })
        } else if (body.indexOf('RIFF') < 0 || body.indexOf('WAVE') < 0) {
          log(`    ASR bad audio: content-type=${headers['content-type'] || ''} len=${body.length}`)
          sendJson(conn, 400, 'Bad Request', { error: { message: 'file must be WAV' } })
        } else {
          log(`    ASR ok: content-type=${headers['content-type'] || ''} len=${body.length}`)
          sendJson(conn, 200, 'OK', { text: '语音测试：杭州今天天气怎么样' })
        }
      } else {
        sendJson(conn, 404, 'Not Found', { error: { message: 'not found: ' + reqPath } })
      }
    } catch (e) {
      log('ERR', e)
      try {
        conn.end()
      } catch (e2) {}
    }
  })
  conn.on('error', (e) => log('CONN ERR', e.message))
}

const options = {
  key: fs.readFileSync(KEY),
  cert: fs.readFileSync(CERT),
  ciphers: 'AES256-SHA:AES128-SHA:@SECLEVEL=0',
  minVersion: 'TLSv1.2',
}
const srv = tls.createServer(options, handle)
srv.on('tlsClientError', (e) => log('TLS handshake failed', e.message))
srv.listen(PORT, '0.0.0.0', () => log(`mock api listening on 0.0.0.0:${PORT} (TLS, self-signed)`))
