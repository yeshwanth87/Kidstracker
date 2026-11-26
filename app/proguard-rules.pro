# Keep Room database & entity models intact during R8 minification
-keep class com.kudoz.app.data.model.BehaviorEntry { *; }
-keep class com.kudoz.app.data.model.BehaviorPreset { *; }
-keep class com.kudoz.app.data.model.KidProfile { *; }
-keep class com.kudoz.app.data.model.MonthlySummary { *; }
-keep class com.kudoz.app.data.local.KudozDatabase { *; }
-keep class * extends androidx.room.RoomDatabase
