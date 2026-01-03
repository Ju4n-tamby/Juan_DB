#!/bin/bash

# Nettoyage
rm -rf bin
mkdir -p bin

# Compilation
# echo "📦 Compilation des fichiers Java..."
javac -d bin $(find src -name "*.java")

# Vérification compilation
if [ $? -ne 0 ]; then
    echo "❌ Erreur pendant la compilation."
    exit 1
fi

# Exécution
# echo "🚀 Exécution du programme..."
# Le classpath doit inclure le dossier bin
java -cp bin display.Main

