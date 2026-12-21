import { NativeModules, NativeEventEmitter, Platform } from 'react-native';

const LINKING_ERROR =
  `The package 'apptrove-expo-sdk' doesn't seem to be linked. Make sure: \n\n` +
  Platform.select({ ios: "- You have run 'pod install'\n", default: '' }) +
  '- You rebuilt the app after installing the package\n' +
  '- You are not using Expo Go\n';

// Fail fast if native module is not available instead of silently masking errors
const module_apptrove = NativeModules.AppTroveExpoSdk
  ? NativeModules.AppTroveExpoSdk
  : new Proxy(
    {},
    {
      get() {
        throw new Error(LINKING_ERROR);
      },
    }
  );

// Lazy-initialize NativeEventEmitter only when needed, not at module load time
// This prevents accessing React Native modules before they're registered
let module_apptrove_emitter: NativeEventEmitter | null = null;

function getEventEmitter(): NativeEventEmitter | null {
  if (module_apptrove_emitter === null) {
    try {
      if (Platform.OS === 'android') {
        module_apptrove_emitter = new NativeEventEmitter();
      } else if (Platform.OS === 'ios' && NativeModules.AppTroveExpoSdk) {
        module_apptrove_emitter = new NativeEventEmitter(NativeModules.AppTroveExpoSdk);
      }
    } catch (e) {
      // Silently fail if NativeEventEmitter can't be created
      // This can happen if React Native modules aren't fully initialized yet
      console.warn('Failed to create NativeEventEmitter:', e);
      return null;
    }
  }
  return module_apptrove_emitter;
}

class AppTroveDeepLink {
  url?: string;
  isDeferred: boolean;
  deepLinkValue?: string;
  partnerId?: string;
  siteId?: string;
  subSiteId?: string;
  campaign?: string;
  campaignId?: string;
  ad?: string;
  adId?: string;
  adSet?: string;
  adSetId?: string;
  channel?: string;
  clickId?: string;
  message?: string;
  p1?: string;
  p2?: string;
  p3?: string;
  p4?: string;
  p5?: string;
  sdkParams?: Record<string, any>;

  constructor(map: Record<string, any>) {
    this.url = map.url;
    this.isDeferred = map.isDeferred || false;
    this.deepLinkValue = map.deepLinkValue;
    this.partnerId = map.partnerId || map.pid;
    this.siteId = map.siteId || map.sid;
    this.subSiteId = map.subSiteId || map.ssid;
    this.campaign = map.campaign || map.camp;
    this.campaignId = map.campaignId || map.campId;
    this.ad = map.ad;
    this.adId = map.adId;
    this.adSet = map.adSet;
    this.adSetId = map.adSetId;
    this.channel = map.channel;
    this.clickId = map.clickId;
    this.message = map.message;
    this.p1 = map.p1;
    this.p2 = map.p2;
    this.p3 = map.p3;
    this.p4 = map.p4;
    this.p5 = map.p5;
    this.sdkParams = map.sdkParams;
  }
}

const AppTroveGender = {
  MALE: "male",
  FEMALE: "female",
  OTHERS: "others"
};

const AppTroveCoarseValue = {
  LOW: 'low',
  MEDIUM: 'medium',
  HIGH: 'high',
} as const;

type AppTroveCoarseValueType =
  (typeof AppTroveCoarseValue)[keyof typeof AppTroveCoarseValue];

class AppTroveConfig {
  appToken: string;
  environment: string;
  secretId: string = '';
  secretKey: string = '';
  manualMode: boolean = false;
  disableOrganicTrack: boolean = false;
  hasDeferredDeeplinkCallback?: boolean;
  attributionParams: Record<string, string> = {};
  region: string = '';
  facebookAppId: string = ''; // Default Facebook App ID
  androidId: string = ''; // Default Android ID
  appId: string = ''; // Default App ID
  encryptionKey: string = ''; // Default Encryption Key
  encryptionType: string = 'AES_GCM'; // Default Encryption Type
  sslPinningEnabled: boolean = false; // SSL certificate pinning, off by default

  static EnvironmentDevelopment: string = "development";
  static EnvironmentProduction: string = "production";
  static EnvironmentTesting: string = "testing";
  static IN: string = "in";
  static GLOBAL: string = "global";

  static EncryptionType = {
    AES_GCM: "AES_GCM"
  };

  constructor(appToken: string, environment: string) {
    this.appToken = appToken;
    this.environment = environment;
  }

  setAppSecret(key: string, value: string): void {
    this.secretId = key;
    this.secretKey = value;
  }

  setManualMode(value: boolean): void {
    this.manualMode = value;
  }

  disableOrganicTracking(value: boolean): void {
    this.disableOrganicTrack = value;
  }

  setDeferredDeeplinkCallbackListener(deferredDeeplinkCallbackListener: (deepLink: AppTroveDeepLink) => void): void {
    if (Platform.OS === "android" || Platform.OS === "ios") {
      const emitter = getEventEmitter();
      if (emitter !== null) {
        this.hasDeferredDeeplinkCallback = true;
        emitter.addListener('apptrove_deferredDeeplink', (data: any) => {
          const deepLink = new AppTroveDeepLink(data);
          deferredDeeplinkCallbackListener(deepLink);
        });
      }
    }
  }

  setAttributionParams(params: Record<string, string>): void {
    if (typeof params !== 'object' || params === null) {
      console.error('Invalid parameters passed to setAttributionParams');
      return;
    }
    this.attributionParams = params;
  }

  setRegion(value: string): void {
    this.region = value;
  }

  setFacebookAppId(value: string): void {
    this.facebookAppId = value;
  }

  setAndroidId(value: string): void {
    this.androidId = value;
  }

  setAppId(value: string): void {
    this.appId = value;
  }

  setEncryptionKey(value: string): void {
    this.encryptionKey = value;
  }

  setEncryptionType(value: string): void {
    this.encryptionType = value;
  }

  setSSLPinningEnabled(value: boolean): void {
    this.sslPinningEnabled = value === true;
  }
}

interface AppTroveSDKProps {
  initialize(config: AppTroveConfig): void;
  setEnabled(value: boolean): void;
  getAppTroveId(): Promise<string>;
  isAppTroveIdReady(): Promise<boolean>;
  setUserId(userId: string): void;
  setUserEmail(userEmail: string): void;
  setUserName(userName: string): void;
  setUserPhone(userPhone: string): void;
  setDOB(dob: string): void;
  setGender(gender: string): void;
  trackAsOrganic(value: boolean): void;
  setLocalRefTrack(value: string, delimiter: string): void;
  setUserAdditionalDetails(userAdditionalMap: Record<string, any>): void;
  waitForATTUserAuthorization(timeoutInterval: number): void;
  updateAppleAdsToken(token: string): void;
  updatePostbackConversion(
    conversionValue: number,
    coarseValue?: AppTroveCoarseValueType,
    lockWindow?: boolean
  ): Promise<string>;
  subscribeDeeplink(): void;
  fireInstall(): void;
  parseDeepLink(value: string): void;
  setIMEI(imei1: string, imei2: string): void;
  setMacAddress(value: string): void;
  setPreinstallAttribution(pid: string, campaign: string, campaignId: string): void;
  storeRetargetting(url: string): void;
  getAd(): Promise<string>;
  getAdID(): Promise<string>;
  getAdSet(): Promise<string>;
  getAdSetID(): Promise<string>;
  getPartner(): Promise<string>;
  getCampaign(): Promise<string>;
  getCampaignID(): Promise<string>;
  getChannel(): Promise<string>;
  getP1(): Promise<string>;
  getP2(): Promise<string>;
  getP3(): Promise<string>;
  getP4(): Promise<string>;
  getP5(): Promise<string>;
  getClickId(): Promise<string>;
  getDlv(): Promise<string>;
  getPid(): Promise<string>;
  getIsRetargeting(): Promise<boolean>;
  trackEvent(event: AppTroveEvent): void;
  createDynamicLink(config: Record<string, any>): Promise<string>;
  resolveDeeplinkUrl(url: string): Promise<Record<string, any>>;
  sendFcmToken(token: string): void;
  sendAPNToken(token: string): void;
}

let AppTroveSDK: AppTroveSDKProps = {
  initialize: function (config: AppTroveConfig) {
    module_apptrove.initializeSDK(config);
  },

  setEnabled: function (value: boolean) {
    module_apptrove.setEnabled(value);
  },

  getAppTroveId: async function () {
    const id = await module_apptrove.getAppTroveId();
    return id;
  },

  isAppTroveIdReady: async function () {
    const ready = await module_apptrove.isAppTroveIdReady();
    return ready === true;
  },

  setUserId: function (userId: string) {
    module_apptrove.setUserId(userId);
  },

  setUserEmail: function (userEmail: string) {
    module_apptrove.setUserEmail(userEmail);
  },

  setUserName: function (userName: string) {
    module_apptrove.setUserName(userName);
  },

  setUserPhone: function (userPhone: string) {
    module_apptrove.setUserPhone(userPhone);
  },

  setDOB: function (dob: string) {
    module_apptrove.setDOB(dob);
  },

  setGender: function (gender: string) {
    module_apptrove.setGender(gender);
  },

  trackAsOrganic: function (value: boolean) {
    module_apptrove.trackAsOrganic(value);
  },

  setLocalRefTrack: function (value: string, delimiter: string) {
    module_apptrove.setLocalRefTrack(value, delimiter);
  },

  setUserAdditionalDetails: function (userAdditionalMap: Record<string, any>) {
    // Pass the map directly to both platforms - Android now handles both nested and direct formats
    module_apptrove.setUserAdditionalDetails(userAdditionalMap);
  },

  waitForATTUserAuthorization: function (timeoutInterval: number) {
    if (Platform.OS === 'ios') {
      module_apptrove.waitForATTUserAuthorization(timeoutInterval);
    }
  },

  updateAppleAdsToken: function (token: string) {
    if (Platform.OS === 'ios') {
      module_apptrove.updateAppleAdsToken(token);
    }
  },

  updatePostbackConversion: function (
    conversionValue: number,
    coarseValue?: AppTroveCoarseValueType,
    lockWindow?: boolean
  ): Promise<string> {
    if (Platform.OS !== 'ios') {
      return Promise.resolve('Not supported on Android');
    }
    const params: Record<string, any> = { conversionValue: conversionValue };
    if (coarseValue !== null && coarseValue !== undefined) {
      params.coarseValue = coarseValue;
    }
    if (lockWindow !== null && lockWindow !== undefined) {
      params.lockWindow = lockWindow;
    }
    return module_apptrove.updatePostbackConversion(params);
  },

  subscribeDeeplink: function () {
    if (Platform.OS === 'ios') {
      module_apptrove.subscribeDeeplink();
    }
  },

  fireInstall: function () {
    module_apptrove.fireInstall();
  },

  parseDeepLink: function (value: string) {
    module_apptrove.parseDeepLink(value);
  },

  setIMEI: function (imei1: string, imei2: string) {
    module_apptrove.setIMEI(imei1, imei2);
  },

  setMacAddress: function (value: string) {
    module_apptrove.setMacAddress(value);
  },

  setPreinstallAttribution: function (pid: string, campaign: string, campaignId: string) {
    if (Platform.OS === 'android') {
      module_apptrove.setPreinstallAttribution(pid, campaign, campaignId);
    }
  },

  storeRetargetting: function (url: string) {
    if (Platform.OS === 'android') {
      module_apptrove.storeRetargetting(url);
    }
  },

  getAd: async function () {
    return await module_apptrove.getAd();
  },

  getAdID: async function () {
    return await module_apptrove.getAdID();
  },

  getAdSet: async function () {
    return await module_apptrove.getAdSet();
  },

  getAdSetID: async function () {
    return await module_apptrove.getAdSetID();
  },

  getPartner: async function () {
    if (Platform.OS === 'android') {
      return await module_apptrove.getPartner();
    }
    return '';
  },

  getCampaign: async function () {
    return await module_apptrove.getCampaign();
  },

  getCampaignID: async function () {
    return await module_apptrove.getCampaignID();
  },

  getChannel: async function () {
    return await module_apptrove.getChannel();
  },

  getP1: async function () {
    return await module_apptrove.getP1();
  },

  getP2: async function () {
    return await module_apptrove.getP2();
  },

  getP3: async function () {
    return await module_apptrove.getP3();
  },

  getP4: async function () {
    return await module_apptrove.getP4();
  },

  getP5: async function () {
    return await module_apptrove.getP5();
  },

  getClickId: async function () {
    return await module_apptrove.getClickId();
  },

  getDlv: async function () {
    return await module_apptrove.getDlv();
  },

  getPid: async function () {
    return await module_apptrove.getPid();
  },

  getIsRetargeting: async function () {
    return await module_apptrove.getIsRetargeting();
  },

  trackEvent: function (apptroveEvent: AppTroveEvent) {
    let isValidArgs = true;
    const props = ['eventId', 'orderId', 'currency', 'couponCode', 'productId', 'param1', 'param2', 'param3', 'param4', 'param5', 'param6', 'param7', 'param8', 'param9', 'param10', 'param11', 'param12', 'param13', 'param14', 'param15'];

    props.forEach((v) => {
      const value = (apptroveEvent as any)[v];
      if (value === null || value === undefined) {
        return;
      }
      if (typeof value !== 'string') {
        isValidArgs = false;
        return;
      }
    });

    if (!isValidArgs || (typeof apptroveEvent.revenue !== 'undefined' && typeof apptroveEvent.revenue !== 'number')) {
      return;
    }

    module_apptrove.trackEvent(apptroveEvent);
  },

  createDynamicLink: async function (config: Record<string, any>): Promise<string> {
    return await module_apptrove.createDynamicLink(config);
  },

  resolveDeeplinkUrl: async function (url: string): Promise<Record<string, any>> {
    return await module_apptrove.resolveDeeplinkUrl(url);
  },

  sendFcmToken: function (token: string) {
    if (Platform.OS === 'android') {
      module_apptrove.sendFcmToken(token);
    }
  },

  sendAPNToken: function (token: string) {
    if (Platform.OS === 'ios') {
      module_apptrove.sendAPNToken(token);
    }
  }
};

class AppTroveEvent {
  eventId: string;
  orderId: string | null = null;
  currency: string | null = null;
  discount: number = 0;
  couponCode: string | null = null;
  productId: string | null = null;
  param1: string | null = null;
  param2: string | null = null;
  param3: string | null = null;
  param4: string | null = null;
  param5: string | null = null;
  param6: string | null = null;
  param7: string | null = null;
  param8: string | null = null;
  param9: string | null = null;
  param10: string | null = null;
  param11: string | null = null;
  param12: string | null = null;
  param13: string | null = null;
  param14: string | null = null;
  param15: string | null = null;
  revenue: number = 0;
  ev: Record<string, any> = {};


  static LEVEL_ACHIEVED: string = "1CFfUn3xEY";
  static ADD_TO_CART: string = "Fy4uC1_FlN";
  static ADD_TO_WISHLIST: string = "AOisVC76YG";
  static COMPLETE_REGISTRATION: string = "mEqP4aD8dU";
  static TUTORIAL_COMPLETION: string = "99VEGvXjN7";
  static PURCHASE: string = "Q4YsqBKnzZ";
  static SUBSCRIBE: string = "B4N_In4cIP";
  static START_TRIAL: string = "jYHcuyxWUW";
  static ACHIEVEMENT_UNLOCKED: string = "xTPvxWuNqm";
  static CONTENT_VIEW: string = "Jwzois1ays";
  static TRAVEL_BOOKING: string = "yP1-ipVtHV";
  static SHARE: string = "dxZXGG1qqL";
  static INVITE: string = "7lnE3OclNT";
  static LOGIN: string = "o91gt1Q0PK";
  static UPDATE: string = "sEQWVHGThl";

  constructor(eventId: string) {
    this.eventId = eventId;
  }

  setEventValue(key: string, value: any): void {
    if (typeof key !== 'string') {
      return;
    }
    this.ev[key] = value;
  }

}

export { AppTroveConfig, AppTroveSDK, AppTroveEvent, AppTroveDeepLink, AppTroveGender, AppTroveCoarseValue };

// Also export for CommonJS compatibility
module.exports = {
  AppTroveConfig,
  AppTroveSDK,
  AppTroveEvent,
  AppTroveDeepLink,
  AppTroveGender,
  AppTroveCoarseValue
}