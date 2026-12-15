# Allow R8 full optimization/shrinking of data models while keeping Room DB generation intact
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class com.kudoz.app.data.local.KudozDatabase_Impl { <init>(); }
