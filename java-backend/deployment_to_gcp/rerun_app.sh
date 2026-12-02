processID=$(pgrep -f '(^| |/)app[^ /]*\.jar')
systemctl status $processID | head -1
