const express = require('express');
const http = require('http');
const { Server } = require('socket.io');
const { spawn } = require('child_process');
const path = require('path');

const app = express();
const server = http.createServer(app);
const io = new Server(server, {
    cors: { origin: "*" }
});

// Native static UI hosting has been removed to isolate backend API cleanly

io.on('connection', (socket) => {
    console.log('A client connected. Spinning up Java ATM instance...');

    // Assumes AtmMachine.class is in the current backend directory
    const javaProcess = spawn('java', ['AtmMachine'], { cwd: __dirname });

    // Send stdout data from Java to the browser
    javaProcess.stdout.on('data', (data) => {
        socket.emit('terminal_output', data.toString());
    });

    // Send stderr data from Java to the browser just in case
    javaProcess.stderr.on('data', (data) => {
        socket.emit('terminal_output', `ERROR: ${data.toString()}`);
    });

    javaProcess.on('close', (code) => {
        socket.emit('terminal_output', `\n[Virtual Machine Terminated with code ${code}]\n`);
        console.log(`Java process exited with code ${code}`);
    });

    // Listen for input from the browser and pipe it to Java stdin
    socket.on('terminal_input', (input) => {
        if (javaProcess && !javaProcess.killed) {
            javaProcess.stdin.write(input + '\n');
        }
    });

    // Clean up when client disconnects
    socket.on('disconnect', () => {
        console.log('Client disconnected. Killing Java process.');
        if (javaProcess && !javaProcess.killed) {
            javaProcess.kill();
        }
    });
});

const PORT = process.env.PORT || 3000;
server.listen(PORT, () => {
    console.log(`ATM Web Virtual Machine listening on http://localhost:${PORT}`);
});
