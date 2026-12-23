package com.nekoadventure.api.screenfx.client;

/**
 * 屏幕特效 API 客户端入口：统一注册全部屏幕特效的客户端接收器与渲染回调。
 * <p>
 * 本模组已在 {@code NekoAdventureClient#onInitializeClient()} 中调用，附属模组无需重复调用。
 */
public final class ScreenEffectsClient {

    private static boolean registered;

    private ScreenEffectsClient() {
    }

    /** 注册所有屏幕特效（幂等，可安全重复调用） */
    public static void register() {
        if (registered) {
            return;
        }
        registered = true;
        ClientScreenShakeHandler.init();
        ClientScreenFlashHandler.init();
        ClientScreenSwayHandler.init();
        ClientSkyImageHandler.init();
        ClientFloorShakeHandler.init();
    }
}
