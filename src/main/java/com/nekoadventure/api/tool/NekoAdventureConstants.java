package com.nekoadventure.api.tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

//本模组及其附属模组必须统一化的常量
public final class NekoAdventureConstants {
    public static final String MOD_ID = "neko-adventure";
    /** API 主版本号，需与 gradle.properties 中的 api_version 保持一致 */
    public static final int API_VERSION = 1;
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
}
