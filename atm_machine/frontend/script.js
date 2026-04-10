// IMPORTANT: Change this URL to your live Render backend URL before deploying to Vercel!
const BACKEND_URL = "http://localhost:https://atm-machine-fkez.onrender.com";
const socket = io(BACKEND_URL);
const terminalOutput = document.getElementById('terminal-output');
const terminalInput = document.getElementById('terminal-input');
const statusBadge = document.querySelector('.status');
let currentInputBuffer = '';

// Clear the "waiting" text on first real load
terminalOutput.innerHTML = '';

socket.on('connect', () => {
    statusBadge.textContent = '● Connected to Java VM';
    statusBadge.className = 'status connected';
});

socket.on('disconnect', () => {
    statusBadge.textContent = '● Disconnected';
    statusBadge.className = 'status disconnected';
});

socket.on('terminal_output', (data) => {
    let rawData = data.toString();

    if (rawData.includes('\x1b[2J') || rawData.includes('\x1b[H')) {
        terminalOutput.innerHTML = '';
        rawData = rawData.replace(/\x1b\[[H|2J]+/g, '');
    }

    const formattedData = rawData.replace(/</g, '<').replace(/>/g, '>');
    if (formattedData.trim() !== '') {
        terminalOutput.innerHTML += formattedData;
    }
    scrollToBottom();
});

function sendCommand() {
    const val = terminalInput.value;
    if (val.trim() !== '') {
        terminalOutput.innerHTML += val + '\n';
    }
    socket.emit('terminal_input', val);
    terminalInput.value = '';
    scrollToBottom();
}

// Enter Key in physical keyboard
terminalInput.addEventListener('keydown', (e) => {
    if (e.key === 'Enter') {
        sendCommand();
    }
});

function scrollToBottom() {
    const atmScreen = document.querySelector('.atm-screen');
    atmScreen.scrollTop = atmScreen.scrollHeight;
}

// Map Virtual Keypad actions
document.querySelectorAll('.key').forEach(button => {
    button.addEventListener('click', () => {
        if (button.classList.contains('num') || button.classList.contains('dot')) {
            terminalInput.value += button.textContent;
            terminalInput.focus();
        } else if (button.classList.contains('clear')) {
            // Delete last character
            terminalInput.value = terminalInput.value.slice(0, -1);
            terminalInput.focus();
        } else if (button.classList.contains('cancel')) {
            // Clear entire input line
            terminalInput.value = '';
            terminalInput.focus();
        } else if (button.classList.contains('enter')) {
            sendCommand();
            terminalInput.focus();
        }
    });
});
