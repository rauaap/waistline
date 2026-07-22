var exec = require('cordova/exec');

var WaistlineWidget = {

  // Push today's calorie total to the home screen widget(s)
  updateCalories: function(calories) {
    exec(null, null, 'WaistlineWidget', 'updateCalories', [Math.round(calories) || 0]);
  },

  // Registers a callback that fires whenever the widget is tapped
  // (including the launch that originally started the app)
  onOpenDiaryToday: function(callback) {
    exec(callback, null, 'WaistlineWidget', 'registerOpenDiaryListener', []);
  }
};

module.exports = WaistlineWidget;
