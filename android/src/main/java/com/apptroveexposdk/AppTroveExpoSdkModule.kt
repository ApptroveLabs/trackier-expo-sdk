package com.apptroveexposdk

import android.net.Uri
import android.util.Log
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
import com.facebook.react.bridge.ReadableMap
import com.facebook.react.modules.core.DeviceEventManagerModule
import com.apptrove.sdk.AttributionParams
import com.apptrove.sdk.DeepLink
import com.apptrove.sdk.DeepLinkListener
import com.apptrove.sdk.AppTroveSDKConfig
import com.apptrove.sdk.dynamic_link.AndroidParameters
import com.apptrove.sdk.dynamic_link.DesktopParameters
import com.apptrove.sdk.dynamic_link.DynamicLink
import com.apptrove.sdk.dynamic_link.IosParameters
import com.apptrove.sdk.dynamic_link.SocialMetaTagParameters

class AppTroveExpoSdkModule(reactContext: ReactApplicationContext) :
        ReactContextBaseJavaModule(reactContext) {

  override fun getName(): String {
    return NAME
  }

  // Example method
  // See https://reactnative.dev/docs/native-modules-android

  @ReactMethod
  fun initializeSDK(initializeMap: ReadableMap) {
    val sdkConfig =
            AppTroveSDKConfig(
                    reactApplicationContext,
                    initializeMap.getString("appToken") ?: "",
                    initializeMap.getString("environment") ?: ""
            )
    sdkConfig.setSDKType("react_native_sdk")
    sdkConfig.setSDKVersion("2.1.6")
    sdkConfig.setAppSecret(
            initializeMap.getString("secretId") ?: "",
            initializeMap.getString("secretKey") ?: ""
    )
    sdkConfig.setManualMode(initializeMap.getBoolean("manualMode"))
    sdkConfig.disableOrganicTracking(initializeMap.getBoolean("disableOrganicTrack"))
    if (initializeMap.hasKey("hasDeferredDeeplinkCallback")) {
      sdkConfig.setDeepLinkListener(
              object : DeepLinkListener {
                override fun onDeepLinking(deepLink: DeepLink) {
                  val deepLinkData = Arguments.createMap()
                  deepLinkData.putString("url", deepLink.getUrl())
                  deepLinkData.putBoolean("isDeferred", deepLink.isDeferred())
                  deepLinkData.putString("deepLinkValue", deepLink.getDeepLinkValue())
                  deepLinkData.putString("partnerId", deepLink.getPartnerId())
                  deepLinkData.putString("pid", deepLink.getPartnerId())
                  deepLinkData.putString("siteId", deepLink.getSiteId())
                  deepLinkData.putString("sid", deepLink.getSiteId())
                  deepLinkData.putString("subSiteId", deepLink.getSubSiteId())
                  deepLinkData.putString("ssid", deepLink.getSubSiteId())
                  deepLinkData.putString("campaign", deepLink.getCampaign())
                  deepLinkData.putString("camp", deepLink.getCampaign())
                  deepLinkData.putString("campaignId", deepLink.getStringValue("campId"))
                  deepLinkData.putString("campId", deepLink.getStringValue("campId"))
                  deepLinkData.putString("ad", deepLink.getStringValue("ad"))
                  deepLinkData.putString("adId", deepLink.getStringValue("adId"))
                  deepLinkData.putString("adSet", deepLink.getStringValue("adSet"))
                  deepLinkData.putString("adSetId", deepLink.getStringValue("adSetId"))
                  deepLinkData.putString("channel", deepLink.getStringValue("channel"))
                  deepLinkData.putString("clickId", deepLink.getStringValue("clickId"))
                  deepLinkData.putString("message", deepLink.getStringValue("message"))
                  deepLinkData.putString("p1", deepLink.getP1())
                  deepLinkData.putString("p2", deepLink.getP2())
                  deepLinkData.putString("p3", deepLink.getP3())
                  deepLinkData.putString("p4", deepLink.getP4())
                  deepLinkData.putString("p5", deepLink.getP5())

                  val sdkParams = Arguments.createMap()
                  deepLink.getSdkParams()?.let { params ->
                    for ((key, value) in params) {
                      sdkParams.putString(key, value.toString())
                    }
                  }
                  deepLink.getData()?.let { data ->
                    for ((key, value) in data) {
                      sdkParams.putString(key, value.toString())
                    }
                  }
                  deepLinkData.putMap("sdkParams", sdkParams)

                  sendEvent(reactApplicationContext, "apptrove_deferredDeeplink", deepLinkData)
                }
              }
      )
    }
    if (initializeMap.hasKey("region")) {
      val regionStr = initializeMap.getString("region")
      if (regionStr != null) {
                val selectedRegion =
                when (regionStr.uppercase()) {
                  "IN" -> AppTroveSDKConfig.Region.IN
                  "GLOBAL" -> AppTroveSDKConfig.Region.GLOBAL
                  else -> {
                    android.util.Log.w("AppTroveExpoSdk", "Unknown region: $regionStr")
                    null
                  }
                }
        selectedRegion?.let { sdkConfig.setRegion(it) }
      }
    }
    if (initializeMap.hasKey("attributionParams") && !initializeMap.isNull("attributionParams")) {
      val attributionMap = initializeMap.getMap("attributionParams")
      if (attributionMap != null) {
        val attributionParams = AttributionParams()
        if (attributionMap.hasKey("ad")) {
          attributionParams.ad = attributionMap.getString("ad") ?: ""
        }
        if (attributionMap.hasKey("partnerId")) {
          attributionParams.parterId = attributionMap.getString("partnerId") ?: ""
        }
        if (attributionMap.hasKey("channel")) {
          attributionParams.channel = attributionMap.getString("channel") ?: ""
        }
        if (attributionMap.hasKey("adId")) {
          attributionParams.adId = attributionMap.getString("adId") ?: ""
        }
        if (attributionMap.hasKey("siteId")) {
          attributionParams.siteId = attributionMap.getString("siteId") ?: ""
        }
        sdkConfig.setAttributionParams(attributionParams)
      }
    } else {
      android.util.Log.d("AppTroveExpoSdk", "attributionParams map is missing or null")
    }

    if (initializeMap.hasKey("facebookAppId")) {
      val facebookAppId = initializeMap.getString("facebookAppId")
      if (facebookAppId != null && facebookAppId.isNotEmpty()) {
        sdkConfig.setFacebookAppId(facebookAppId)
      }
    }

    if (initializeMap.hasKey("androidId")) {
      val androidId = initializeMap.getString("androidId")
      if (androidId != null && androidId.isNotEmpty()) {
        sdkConfig.setAndroidId(androidId)
      }
    }

    if (initializeMap.hasKey("appId")) {
      val appId = initializeMap.getString("appId")
      if (appId != null && appId.isNotEmpty()) {
        sdkConfig.setAppID(appId)
      }
    }

    if (initializeMap.hasKey("encryptionType")) {
      val encryptionTypeStr = initializeMap.getString("encryptionType")
      if (encryptionTypeStr != null) {
        sdkConfig.setEncryptionType(AppTroveSDKConfig.EncryptionType.AES_GCM)
      }
    }

    if (initializeMap.hasKey("encryptionKey")) {
      val encryptionKey = initializeMap.getString("encryptionKey")
      if (encryptionKey != null && encryptionKey.isNotEmpty()) {
        sdkConfig.setEncryptionKey(encryptionKey)
      }
    }

    if (checkKey(initializeMap, "sslPinningEnabled")) {
      sdkConfig.setSSLPinningEnabled(initializeMap.getBoolean("sslPinningEnabled"))
    }

    com.apptrove.sdk.AppTroveSDK.initialize(sdkConfig)
  }

  @ReactMethod
  fun setEnabled(value: Boolean) {
    com.apptrove.sdk.AppTroveSDK.setEnabled(value)
  }

  @ReactMethod
  fun getAppTroveId(promise: Promise) {
    val id = com.apptrove.sdk.AppTroveSDK.getAppTroveId()
    promise.resolve(id)
  }

  @ReactMethod
  fun isAppTroveIdReady(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.isAppTroveIdReady())
  }

  @ReactMethod
  fun setUserId(userId: String) {
    com.apptrove.sdk.AppTroveSDK.setUserId(userId)
  }

  @ReactMethod
  fun trackAsOrganic(value: Boolean) {
    com.apptrove.sdk.AppTroveSDK.trackAsOrganic(value)
  }

  @ReactMethod
  fun setUserEmail(userEmail: String) {
    com.apptrove.sdk.AppTroveSDK.setUserEmail(userEmail)
  }

  @ReactMethod
  fun setUserName(userName: String) {
    com.apptrove.sdk.AppTroveSDK.setUserName(userName)
  }

  @ReactMethod
  fun setUserPhone(userPhone: String) {
    com.apptrove.sdk.AppTroveSDK.setUserPhone(userPhone)
  }

  @ReactMethod
  fun setDOB(dob: String) {
    com.apptrove.sdk.AppTroveSDK.setDOB(dob)
  }

  @ReactMethod
  fun setGender(gender: String) {
    val nativeGender = when (gender.lowercase()) {
      "male" -> com.apptrove.sdk.AppTroveSDK.Gender.Male
      "female" -> com.apptrove.sdk.AppTroveSDK.Gender.Female
      else -> com.apptrove.sdk.AppTroveSDK.Gender.Others
    }
    com.apptrove.sdk.AppTroveSDK.setGender(nativeGender)
  }

  @ReactMethod
  fun storeRetargetting(url: String) {
    com.apptrove.sdk.AppTroveSDK.storeRetargetting(reactApplicationContext, url)
  }

  @ReactMethod
  fun parseDeepLink(uri: String) {
    val data = Uri.parse(uri)
    com.apptrove.sdk.AppTroveSDK.parseDeepLink(data)
  }

  @ReactMethod
  fun sendFcmToken(token: String) {
    com.apptrove.sdk.AppTroveSDK.sendFcmToken(token)
  }

  @ReactMethod
  fun getAd(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getAd())
  }

  @ReactMethod
  fun getAdID(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getAdID())
  }

  @ReactMethod
  fun getAdSet(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getAdSet())
  }

  @ReactMethod
  fun getAdSetID(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getAdSetID())
  }

  @ReactMethod
  fun getPartner(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getPartner())
  }

  @ReactMethod
  fun getCampaign(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getCampaign())
  }

  @ReactMethod
  fun getCampaignID(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getCampaignID())
  }

  @ReactMethod
  fun getChannel(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getChannel())
  }

  @ReactMethod
  fun getP1(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getP1())
  }

  @ReactMethod
  fun getP2(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getP2())
  }

  @ReactMethod
  fun getP3(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getP3())
  }

  @ReactMethod
  fun getP4(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getP4())
  }

  @ReactMethod
  fun getP5(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getP5())
  }

  @ReactMethod
  fun getClickId(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getClickId())
  }

  @ReactMethod
  fun getDlv(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getDlv())
  }

  @ReactMethod
  fun getPid(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getPid())
  }

  @ReactMethod
  fun getIsRetargeting(promise: Promise) {
    promise.resolve(com.apptrove.sdk.AppTroveSDK.getIsRetargeting())
  }

  @ReactMethod
  fun setPreinstallAttribution(pid: String, campaign: String, campaignId: String) {
    com.apptrove.sdk.AppTroveSDK.setPreinstallAttribution(pid, campaign, campaignId)
  }

  @ReactMethod
  fun setLocalRefTrack(value: Boolean, delimiter: String) {
    com.apptrove.sdk.AppTroveSDK.setLocalRefTrack(value, delimiter)
  }

  @ReactMethod
  fun fireInstall() {
    com.apptrove.sdk.AppTroveSDK.fireInstall()
  }

  @ReactMethod
  fun setIMEI(imei1: String, imei2: String) {
    com.apptrove.sdk.AppTroveSDK.setIMEI(imei1, imei2)
  }

  @ReactMethod
  fun setMacAddress(macAddress: String) {
    com.apptrove.sdk.AppTroveSDK.setMacAddress(macAddress)
  }

  @ReactMethod
  fun setUserAdditionalDetails(userAdditionalDetailsMap: ReadableMap) {
    android.util.Log.d("apptrovesdk", "JS map received: $userAdditionalDetailsMap")

    // Check if the map has a nested "userAdditionalMap" key (for backward compatibility)
    // or use the map directly if it's already the user details
    val map = if (checkKey(userAdditionalDetailsMap, "userAdditionalMap")) {
      userAdditionalDetailsMap.getMap("userAdditionalMap")
    } else {
      userAdditionalDetailsMap
    }

    if (map != null) {
      val userAdditionalDetail = AppTroveUtil.toMap(map)
      if (userAdditionalDetail != null) {
        // Optional: clean/map to string values if needed
        val ev = LinkedHashMap<String, Any>()
        for ((key, value) in userAdditionalDetail) {
          ev[key] = value?.toString() ?: ""
        }

        android.util.Log.d("apptrovesdk", "Passing to SDK: ${ev.toString()}")
        com.apptrove.sdk.AppTroveSDK.setUserAdditionalDetails(ev) // this calls your Kotlin method
      }
    }
  }

  @ReactMethod
  fun trackEvent(eventMap: ReadableMap) {
    val appTroveEvent = com.apptrove.sdk.AppTroveEvent(eventMap.getString("eventId") ?: "")

    appTroveEvent.orderId = eventMap.getString("orderId")
    appTroveEvent.currency = eventMap.getString("currency")
    appTroveEvent.couponCode = eventMap.getString("couponCode")
    appTroveEvent.productId = eventMap.getString("productId")
    appTroveEvent.discount = eventMap.getDouble("discount").toFloat()
    appTroveEvent.param1 = eventMap.getString("param1")
    appTroveEvent.param2 = eventMap.getString("param2")
    appTroveEvent.param3 = eventMap.getString("param3")
    appTroveEvent.param4 = eventMap.getString("param4")
    appTroveEvent.param5 = eventMap.getString("param5")
    appTroveEvent.param6 = eventMap.getString("param6")
    appTroveEvent.param7 = eventMap.getString("param7")
    appTroveEvent.param8 = eventMap.getString("param8")
    appTroveEvent.param9 = eventMap.getString("param9")
    appTroveEvent.param10 = eventMap.getString("param10")
    appTroveEvent.param11 = if (checkKey(eventMap, "param11")) eventMap.getString("param11") else null
    appTroveEvent.param12 = if (checkKey(eventMap, "param12")) eventMap.getString("param12") else null
    appTroveEvent.param13 = if (checkKey(eventMap, "param13")) eventMap.getString("param13") else null
    appTroveEvent.param14 = if (checkKey(eventMap, "param14")) eventMap.getString("param14") else null
    appTroveEvent.param15 = if (checkKey(eventMap, "param15")) eventMap.getString("param15") else null
    appTroveEvent.revenue = eventMap.getDouble("revenue")

    val eventValues = AppTroveUtil.toMap(eventMap.getMap("ev"))
    val ev = LinkedHashMap<String, Any>()
    eventValues?.let {
      for ((key, value) in it) {
        ev[key] = value.toString()
      }
    }
    appTroveEvent.ev = ev
    com.apptrove.sdk.AppTroveSDK.trackEvent(appTroveEvent)
  }

  private fun checkKey(map: ReadableMap, key: String): Boolean {
    return map.hasKey(key) && !map.isNull(key)
  }

  private fun sendEvent(reactContext: ReactApplicationContext, eventName: String, params: Any?) {
    reactContext
            .getJSModule(DeviceEventManagerModule.RCTDeviceEventEmitter::class.java)
            .emit(eventName, params)
  }

  @ReactMethod
  fun createDynamicLink(config: ReadableMap, promise: Promise) {
    try {
      val builder = DynamicLink.Builder()

      if (config.hasKey("templateId")) {
        builder.setTemplateId(config.getString("templateId") ?: "")
      }
      if (config.hasKey("link")) {
        builder.setLink(Uri.parse(config.getString("link") ?: ""))
      }
      if (config.hasKey("domainUriPrefix")) {
        builder.setDomainUriPrefix(config.getString("domainUriPrefix") ?: "")
      }
      if (config.hasKey("deepLinkValue")) {
        builder.setDeepLinkValue(config.getString("deepLinkValue") ?: "")
      }
      if (config.hasKey("androidParameters")) {
        val androidParams = config.getMap("androidParameters")
        if (androidParams != null) {
          val androidBuilder = AndroidParameters.Builder()
          if (androidParams.hasKey("redirectLink")) {
            androidBuilder.setRedirectLink(androidParams.getString("redirectLink") ?: "")
          }
          builder.setAndroidParameters(androidBuilder.build())
        }
      }
      if (config.hasKey("iosParameters")) {
        val iosParams = config.getMap("iosParameters")
        if (iosParams != null) {
          val iosBuilder = IosParameters.Builder()
          if (iosParams.hasKey("redirectLink")) {
            iosBuilder.setRedirectLink(iosParams.getString("redirectLink") ?: "")
          }
          builder.setIosParameters(iosBuilder.build())
        }
      }
      if (config.hasKey("desktopParameters")) {
        val desktopParams = config.getMap("desktopParameters")
        if (desktopParams != null) {
          val desktopBuilder = DesktopParameters.Builder()
          if (desktopParams.hasKey("redirectLink")) {
            desktopBuilder.setRedirectLink(desktopParams.getString("redirectLink") ?: "")
          }
          builder.setDesktopParameters(desktopBuilder.build())
        }
      }
      if (config.hasKey("socialMetaTagParameters")) {
        val meta = config.getMap("socialMetaTagParameters")
        if (meta != null) {
          val metaBuilder = SocialMetaTagParameters.Builder()
          if (meta.hasKey("title")) {
            metaBuilder.setTitle(meta.getString("title") ?: "")
          }
          if (meta.hasKey("description")) {
            metaBuilder.setDescription(meta.getString("description") ?: "")
          }
          if (meta.hasKey("imageLink")) {
            metaBuilder.setImageLink(meta.getString("imageLink") ?: "")
          }
          builder.setSocialMetaTagParameters(metaBuilder.build())
        }
      }
      if (config.hasKey("sdkParameters")) {
        val sdkParams = config.getMap("sdkParameters")
        if (sdkParams != null) {
          val paramMap = HashMap<String, String>()
          val iterator = sdkParams.keySetIterator()
          while (iterator.hasNextKey()) {
            val key = iterator.nextKey()
            paramMap[key] = sdkParams.getString(key) ?: ""
          }
          builder.setSDKParameters(paramMap)
        }
      }
      if (config.hasKey("attributionParameters")) {
        val attrParams = config.getMap("attributionParameters")
        if (attrParams != null) {
          val channel =
                  if (attrParams.hasKey("channel")) attrParams.getString("channel") ?: "" else ""
          val campaign =
                  if (attrParams.hasKey("campaign")) attrParams.getString("campaign") ?: "" else ""
          val mediaSource =
                  if (attrParams.hasKey("mediaSource")) attrParams.getString("mediaSource") ?: ""
                  else ""
          val p1 = if (attrParams.hasKey("p1")) attrParams.getString("p1") ?: "" else ""
          val p2 = if (attrParams.hasKey("p2")) attrParams.getString("p2") ?: "" else ""
          val p3 = if (attrParams.hasKey("p3")) attrParams.getString("p3") ?: "" else ""
          val p4 = if (attrParams.hasKey("p4")) attrParams.getString("p4") ?: "" else ""
          val p5 = if (attrParams.hasKey("p5")) attrParams.getString("p5") ?: "" else ""
          builder.setAttributionParameters(channel, campaign, mediaSource, p1, p2, p3, p4, p5)
        }
      }

      val dynamicLink = builder.build()
      com.apptrove.sdk.AppTroveSDK.createDynamicLink(
              dynamicLink,
              { dynamicLinkUrl ->
                promise.resolve(dynamicLinkUrl)
                Unit
              },
              { error ->
                promise.reject("CREATE_DYNAMIC_LINK_FAILED", error)
                Unit
              }
      )
    } catch (e: Exception) {
      promise.reject("CREATE_DYNAMIC_LINK_EXCEPTION", e)
    }
  }

  @ReactMethod
  fun resolveDeeplinkUrl(url: String, promise: Promise) {
    com.apptrove.sdk.AppTroveSDK.resolveDeeplinkUrl(
            url,
            { resultUrl ->
              try {
                val result = Arguments.createMap()
                result.putString("url", resultUrl.url)
                val sdkParamsMap = Arguments.createMap()
                resultUrl.sdkParams?.forEach { (key, value) ->
                  sdkParamsMap.putString(key, value.toString())
                }
                result.putMap("sdkParams", sdkParamsMap)
                promise.resolve(result)
                Unit
              } catch (e: Exception) {
                promise.reject("DL_PARSE_ERROR", e)
                Unit
              }
            },
            { error ->
              promise.reject("RESOLVE_DEEPLINK_FAILED", error)
              Unit
            }
    )
  }

  companion object {
    const val NAME = "AppTroveExpoSdk"
  }
}
