# R8 shrinking rules for DeepSeek Youth (minSdk 6).
# The app classes are referenced by AndroidManifest.xml and have no reflection, so keep them as-is.
-keep class com.skiptopic.dcy.** { *; }

# SpongyCastle is only used through its lightweight TLS/crypto API + Base64 encoder;
# the unused JCE provider/x509 helper classes can be stripped and obfuscated.
-dontwarn org.spongycastle.**
-dontwarn javax.**
