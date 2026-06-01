const fs = require('fs');
const content = fs.readFileSync('app/src/main/java/com/example/ui/screens/MainAppScreen.kt', 'utf8');

const regexes = [
  { name: 'MainAppScreen.kt', regex: /^(package com\.example\.ui\.screens[\s\S]*?)(?=\/\/ 1\. SPLASH SCREEN)/m },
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
  { name: 'SharedComponents.kt', regex: /^(\/\/ 11\. BOTTOM NAV BAR[\s\S]*)$/m }
];

const fileContents = {};

// We get imports but account for blank lines and stuff
// A safer regex for all imports up to the first actual code like a val, fun or class:
const importsMatch = content.match(/^(package com\.example\.ui\.screens[\s\S]*?)(?=@Composable|val|fun|class|interface)/);
// Wait, there are some val definitions before anything else.
// E.g. val BrandPurple = Color(...)
// Let's just match import lines specifically
let importsOnly = 'package com.example.ui.screens\n\n';
const importLines = content.match(/^import .*$/gm);
if (importLines) {
    importsOnly += importLines.join('\n') + '\n\n';
}

regexes.forEach(({ name, regex }) => {
    const match = content.match(regex);
    if(match) {
        let fileContent = match[1];
        if (name !== 'MainAppScreen.kt') {
            fileContent = importsOnly + fileContent;
        }
        fileContents[name] = fileContent;
    } else {
        console.error("Could not match regex for " + name);
        process.exit(1);
    }
});

fs.writeFileSync('app/src/main/java/com/example/ui/screens/MainAppScreen.kt', fileContents['MainAppScreen.kt']);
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
fs.writeFileSync('app/src/main/java/com/example/ui/screens/SharedComponents.kt', fileContents['SharedComponents.kt']);

console.log("Extraction complete!");
