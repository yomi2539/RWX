package io.github.rwx

import org.koin.mp.KoinPlatform.getKoin

object AppMetadataBridge {
    @JvmStatic
    fun packageName(): String = current().packageName

    @JvmStatic
    fun installerPackageName(): String = current().installerPackageName

    @JvmStatic
    fun compatibleCoreVersionCode(): Int = current().compatibleCoreVersionCode

    @JvmStatic
    fun signature(): String? = current().signature

    private fun current(): AppMetadata {
        return runCatching { getKoin().get<AppMetadata>() }.getOrDefault(AppMetadata())
    }
}
data class AppMetadata(
    val packageName: String = "com.corrodinggames.rts.gdx",
    val installerPackageName: String = "java-gdx",
    val versionName: String = VERSION_NAME,
    val versionCode: Int = AppVersion.CODE,
    val compatibleCoreVersionCode: Int = COMPATIBLE_CORE_VERSION_CODE,
    val signature: String? = null,
) {
    companion object {
        const val APP_NAME = "Rusted Warfare Extension"
        const val VERSION_NAME = AppVersion.NAME
        const val COMPATIBLE_CORE_VERSION_CODE = 176
    }
}