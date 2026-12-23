@echo off
cd /d "%~dp0"
ollama list
if errorlevel 1 (
 echo Install and open Ollama from https://ollama.com/download then retry.
 pause
 exit /b 1
)
echo Download Qwen3 4B once, about 2.5 GB.
ollama pull qwen3:4b
if errorlevel 1 (
 pause
 exit /b 1
)
call Start.cmd
