// k6_ramp.js
import http from "k6/http";
import { check } from "k6";

const TARGET = __ENV.TARGET || "http://host.docker.internal:8090"; // or http://localhost:8090
const URL = `${TARGET}/api/notebooks`;

export let options = {
    stages: [
        { duration: "20s", target: 10 },
        { duration: "30s", target: 50 },
        { duration: "60s", target: 200 },
        { duration: "90s", target: 500 },
        { duration: "60s", target: 1000 }, // increase only if host can handle
        { duration: "30s", target: 0 }
    ],
    thresholds: {
        "http_req_duration": ["p(95)<500"], // adjust to your SLO
        "http_req_failed": ["rate<0.02"]
    }
};



export default function () {
    let res = http.get(`${__ENV.TARGET}`, {
        headers: { "Accept": "application/json" },
    });

    // Check 200
    let ok = check(res, { "status is 200": (r) => r.status === 200 });

    // Agar fail hai to bhi log karo
    if (!ok) {
        console.log(`FAILED with status: ${res.status}, body: ${res.body.substring(0,100)}`);
    }
}

