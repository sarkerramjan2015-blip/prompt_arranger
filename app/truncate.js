const fs = require('fs');
const content = fs.readFileSync('app/src/main/java/com/example/ui/screens/MainAppScreen.kt', 'utf8');
const truncated = content.substring(0, content.indexOf('// 1. SPLASH SCREEN'));
fs.writeFileSync('app/src/main/java/com/example/ui/screens/MainAppScreen.kt', truncated);
console.log('Truncated to ' + truncated.split('\n').length + ' lines');
