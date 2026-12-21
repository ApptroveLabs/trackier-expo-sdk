const { withAppBuildGradle, withDangerousMod } = require('@expo/config-plugins');
const fs = require('fs');
const path = require('path');

// apptrove-ios-sdk 2.1.x is published to AppTrove's own specs repo, not CocoaPods trunk.
const APPTROVE_SPECS_SOURCE = "source 'https://github.com/ApptroveLabs/AppTroveSpecs.git'";
const COCOAPODS_CDN_SOURCE = "source 'https://cdn.cocoapods.org/'";

function withAppTroveAndroid(config) {
  return withAppBuildGradle(config, (config) => {
    const dep = `implementation "com.google.android.gms:play-services-ads-identifier:18.2.0"`;

    if (!config.modResults.contents.includes('play-services-ads-identifier')) {
      config.modResults.contents = config.modResults.contents.replace(
        /dependencies\s*{/,
        `dependencies {\n    ${dep}`
      );
    }

    return config;
  });
}

// function withAppTroveIOS(config) {
//   return withDangerousMod(config, [
//     'ios',
//     async (config) => {
//       const podfilePath = path.join(
//         config.modRequest.platformProjectRoot,
//         'Podfile'
//       );

//       let podfile = fs.readFileSync(podfilePath, 'utf-8');

//       if (!podfile.includes("pod 'apptrove-ios-sdk'")) {
//         podfile += `\npod 'apptrove-ios-sdk'\n`;
//         fs.writeFileSync(podfilePath, podfile);
//       }

//       return config;
//     },
//   ]);
// }

function addPodfileSources(podfile) {
  if (podfile.includes('ApptroveLabs/AppTroveSpecs')) {
    return podfile;
  }
  // The AppTrove source goes first so it wins for apptrove-ios-sdk.
  const lines = [APPTROVE_SPECS_SOURCE];
  // A Podfile with no source lines uses CocoaPods trunk implicitly. Declaring any
  // source turns that off, so add the CDN back. If the Podfile already declares its
  // own sources, leave its choice of sources alone.
  const declaresSources = /^\s*source\s+['"]/m.test(podfile);
  if (!declaresSources) {
    lines.push(COCOAPODS_CDN_SOURCE);
  }
  return `${lines.join('\n')}\n${podfile}`;
}

function withAppTrovePodSources(config) {
  return withDangerousMod(config, [
    'ios',
    async (modConfig) => {
      const podfilePath = path.join(
        modConfig.modRequest.platformProjectRoot,
        'Podfile'
      );
      const podfile = fs.readFileSync(podfilePath, 'utf-8');
      const updated = addPodfileSources(podfile);
      if (updated !== podfile) {
        fs.writeFileSync(podfilePath, updated);
      }
      return modConfig;
    },
  ]);
}

module.exports = function withAppTrove(config) {
  config = withAppTroveAndroid(config);
  // config = withAppTroveIOS(config);
  config = withAppTrovePodSources(config);
  return config;
};

module.exports.addPodfileSources = addPodfileSources;
