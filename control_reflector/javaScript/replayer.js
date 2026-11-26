import WebSocket from 'ws';

import { readFileSync } from 'fs';

const ws = new WebSocket("ws://localhost:3000");
try {
  const fileContent = readFileSync('recorder.txt', 'utf8');

  ws.on('open', () => {
      for (let line of fileContent.split('\n')) {
          let trimLine = line.trim();
          if (trimLine != '' && trimLine.at(0) != '#') {
              ws.send(line);
          }
      }
  })
} catch (err) {
  console.log(err);
}