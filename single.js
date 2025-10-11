import http from "k6/http";

export default function () {
    let res = http.get(`${__ENV.TARGET}`, {
        headers: { "Accept": "application/json" },
    });
    console.log(`STATUS: ${res.status}`);
    console.log(`BODY: ${res.body.substring(0,200)}`);
}
