var exec = require("cordova/exec");

function VPNDetection() {}

VPNDetection.prototype.detectActiveVPN = function (successCallback, errorCallback) {
  exec(successCallback, errorCallback, "VPNDetection", "detectActiveVPN", [{}]);
};

module.exports = new VPNDetection();
