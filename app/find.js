const { execSync } = require('child_process');
try {
  const out = execSync('find / -name "SharedComponents.kt" 2>/dev/null').toString();
  console.log("Found: \n" + out);
} catch (e) {
  console.log("Error: " + e);
}
