#!/bin/bash
echo "Compiling PacMan game..."
javac *.java
if [ $? -ne 0 ]; then
    echo "Compilation failed!"
    exit 1
fi
echo "Compilation successful!"
echo "Starting PacMan game..."
java App

