const { execSync } = require('child_process');
execSync('git checkout -- app/src/main/java/com/example/ui/screens/MainAppScreen.kt');
console.log('Restored MainAppScreen.kt from git');
