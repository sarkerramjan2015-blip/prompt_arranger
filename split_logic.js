const fs = require('fs');
const content = fs.readFileSync('app/src/main/java/com/example/ui/screens/MainAppScreen.kt', 'utf8');

// The file has demarcations:
// // 1. SPLASH SCREEN (Prompt Arrange)
// // 2. ONBOARDING SCREEN
// // 3. LOGIN SCREEN
// // 4. HOME DASHBOARD SCREEN
// // 5. FAVORITES SCREEN
// // 6. CATEGORIES SCREEN
// // 7. TEMPLATES SCREEN
// // 8. SETTINGS SCREEN
// // 9. PROMPT DETAILS SCREEN
// // 10. CREATE / EDIT PROMPT WORKSPACE FORM
// // 11. BOTTOM NAV BAR

const regexes = [
  { name: 'BaseAndMainAppScreen.kt', regex: /^(package com\.example\.ui\.screens[\s\S]*?)(?=\/\/ 1\. SPLASH SCREEN)/m },
  { name: 'SplashScreenView.kt', regex: /^(\/\/ 1\. SPLASH SCREEN[\s\S]*?)(?=\/\/ 2\. ONBOARDING SCREEN)/m },
  { name: 'OnboardingView.kt', regex: /^(\/\/ 2\. ONBOARDING SCREEN[\s\S]*?)(?=\/\/ 3\. LOGIN SCREEN)/m },
  { name: 'LoginView.kt', regex: /^(\/\/ 3\. LOGIN SCREEN[\s\S]*?)(?=\/\/ 4\. HOME DASHBOARD SCREEN)/m },
  { name: 'DashboardScreen.kt', regex: /^(\/\/ 4\. HOME DASHBOARD SCREEN[\s\S]*?)(?=\/\/ 5\. FAVORITES SCREEN)/m },
  { name: 'FavoritesScreen.kt', regex: /^(\/\/ 5\. FAVORITES SCREEN[\s\S]*?)(?=\/\/ 6\. CATEGORIES SCREEN)/m },
  { name: 'CategoriesScreen.kt', regex: /^(\/\/ 6\. CATEGORIES SCREEN[\s\S]*?)(?=\/\/ 7\. TEMPLATES SCREEN)/m },
  { name: 'TemplatesScreen.kt', regex: /^(\/\/ 7\. TEMPLATES SCREEN[\s\S]*?)(?=\/\/ 8\. SETTINGS SCREEN)/m },
  { name: 'SettingsScreen.kt', regex: /^(\/\/ 8\. SETTINGS SCREEN[\s\S]*?)(?=\/\/ 9\. PROMPT DETAILS SCREEN)/m },
  { name: 'DetailPromptScreen.kt', regex: /^(\/\/ 9\. PROMPT DETAILS SCREEN[\s\S]*?)(?=\/\/ 10\. CREATE \/ EDIT PROMPT WORKSPACE FORM)/m },
  { name: 'CreateEditPromptScreen.kt', regex: /^(\/\/ 10\. CREATE \/ EDIT PROMPT WORKSPACE FORM[\s\S]*?)(?=\/\/ 11\. BOTTOM NAV BAR)/m },
  { name: 'BottomNavAndShared.kt', regex: /^(\/\/ 11\. BOTTOM NAV BAR[\s\S]*)$/m }
];

let remainingContent = content;
const fileContents = {};

// We can also extract imports
const importsMatch = content.match(/^(package com\.example\.ui\.screens\s*(import .+?\n)+)/s);
const imports = importsMatch ? importsMatch[1] : '';

regexes.forEach(({ name, regex }) => {
    const match = content.match(regex);
    if(match) {
        let fileContent = match[1];
        if (name !== 'BaseAndMainAppScreen.kt') {
            fileContent = imports + "\n" + fileContent;
        }
        fileContents[name] = fileContent;
    } else {
        console.log("Could not match regex for " + name);
    }
});

fs.writeFileSync('app/src/main/java/com/example/ui/screens/BaseAndMainAppScreen.kt', fileContents['BaseAndMainAppScreen.kt']);
fs.writeFileSync('app/src/main/java/com/example/ui/screens/SplashScreenView.kt', fileContents['SplashScreenView.kt']);
fs.writeFileSync('app/src/main/java/com/example/ui/screens/OnboardingView.kt', fileContents['OnboardingView.kt']);
fs.writeFileSync('app/src/main/java/com/example/ui/screens/LoginView.kt', fileContents['LoginView.kt']);
fs.writeFileSync('app/src/main/java/com/example/ui/screens/DashboardScreen.kt', fileContents['DashboardScreen.kt']);
fs.writeFileSync('app/src/main/java/com/example/ui/screens/FavoritesScreen.kt', fileContents['FavoritesScreen.kt']);
fs.writeFileSync('app/src/main/java/com/example/ui/screens/CategoriesScreen.kt', fileContents['CategoriesScreen.kt']);
fs.writeFileSync('app/src/main/java/com/example/ui/screens/TemplatesScreen.kt', fileContents['TemplatesScreen.kt']);
fs.writeFileSync('app/src/main/java/com/example/ui/screens/SettingsScreen.kt', fileContents['SettingsScreen.kt']);
fs.writeFileSync('app/src/main/java/com/example/ui/screens/DetailPromptScreen.kt', fileContents['DetailPromptScreen.kt']);
fs.writeFileSync('app/src/main/java/com/example/ui/screens/CreateEditPromptScreen.kt', fileContents['CreateEditPromptScreen.kt']);
fs.writeFileSync('app/src/main/java/com/example/ui/screens/BottomNavAndShared.kt', fileContents['BottomNavAndShared.kt']);

// Delete original single file
// fs.unlinkSync('app/src/main/java/com/example/ui/screens/MainAppScreen.kt');
console.log("Extraction complete!");
