import WebSocket from 'ws';
import { writeFile, appendFile } from 'fs/promises';
const ws = new WebSocket("ws://localhost:3000");

writeFile('recorder.txt', '');

ws.on('message', (msg) => {
    appendFile('recorder.txt', msg.toString()+'\n');
});

  