#!/usr/bin/env bash
echo
echo -------------------
echo Killing nginx
echo -------------------
echo
taskkill //IM nginx.exe //F

echo
echo -------------------
echo Start nginx
echo -------------------
echo
echo Starting nginx ...
nohup nginx -c nginx.conf -p "$(pwd)" &
echo Started
