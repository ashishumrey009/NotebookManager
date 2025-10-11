// k6_const_rate.js
import http from "k6/http";
import { check } from "k6";

const TARGET = __ENV.TARGET || "http://host.docker.internal:8090";
const URL = `${TARGET}/api/notebooks`;
const RATE = +(__ENV.RATE || 200); // RPS, pass via env

export let options = {
    scenarios: {
        constant: {
            executor: "constant-arrival-rate",
            rate: RATE,
            timeUnit: "1s",
            duration: "60s",
            preAllocatedVUs: 200,
            maxVUs: 2000
        }
    },
    thresholds: {
        "http_req_duration": ["p(95)<500"],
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