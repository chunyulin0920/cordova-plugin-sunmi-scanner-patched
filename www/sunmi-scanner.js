var exec = require('cordova/exec');

var PLUGIN_NAME = 'SunmiScanner';

/**
 * scan(options) -> Promise<{text:string, format:string, items:Array<{text,format}>}>
 * options:
 *  - ppi: number (default 0x0003)
 *  - showAlbum: boolean (default false)
 *  - playSound: boolean (default true)
 *  - playVibrate: boolean (default false)
 *  - inverseQR: boolean (default true)
 *  - multiCode: boolean (default false)
 *  - showSetting: boolean (default true)
 */
var SunmiScanner = {
  scan: function (options) {
    options = options || {};
    return new Promise(function (resolve, reject) {
      exec(resolve, reject, PLUGIN_NAME, 'scan', [options]);
    });
  }
};

module.exports = SunmiScanner;
