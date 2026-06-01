const fs = require('fs');
const content = fs.readFileSync('app/src/main/java/com/example/ui/screens/MainAppScreen.kt', 'utf8');
console.log(content.length);
