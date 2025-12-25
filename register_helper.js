const http = require('http');

// Data user yang mau dibuat
const postData = JSON.stringify({
    username: "pengguna",
    password: "pengguna123"
});

const options = {
    hostname: 'localhost',
    port: 3000,
    path: '/register',
    method: 'POST',
    headers: {
        'Content-Type': 'application/json',
        'Content-Length': Buffer.byteLength(postData)
    }
};

console.log("Mencoba mendaftarkan user 'pengguna'...");

const req = http.request(options, (res) => {
    console.log(`STATUS: ${res.statusCode}`);
    res.setEncoding('utf8');
    res.on('data', (chunk) => {
        console.log(`RESPONSE: ${chunk}`);
    });
});

req.on('error', (e) => {
    console.error(`Gagal melakukan request: ${e.message}`);
});

// Tulis data ke request body
req.write(postData);
req.end();
