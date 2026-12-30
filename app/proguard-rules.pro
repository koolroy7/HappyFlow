# Keep Kotlin metadata and coroutines/Compose/Room essentials safely
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature,InnerClasses,EnclosingMethod

# Room entities and DAOs
-keep class com.example.data.db.** { *; }

# Keep domain models used across Compose/JSON serialization
-keepclassmembers enum com.example.domain.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers enum com.example.backup.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keepclassmembers enum com.example.ui.theme.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep BackupCrypto metadata helper & WorkManager worker constructor
-keep class com.example.backup.EncryptedBackupWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Google Play Services Auth / Identity
-keep class com.google.android.gms.auth.** { *; }
-keep class com.google.android.gms.common.api.Status { *; }
-keep class com.google.android.gms.common.api.ApiException { *; }
-dontwarn com.google.android.gms.**
