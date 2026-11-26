import WebSocket from 'ws';
import * as readline from 'readline';

const ws = new WebSocket("ws://localhost:3000");

const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout
});

ws.on('message', (msg) => {
    console.log(`>${msg.toString()}`);
});

ws.on('open', () => {
    rl.on('line', (input) => {
        if (input === "quit") {
            ws.close();
            rl.close();
            process.exit(0);
        } else {
            ws.send(input);
        }
    });
});