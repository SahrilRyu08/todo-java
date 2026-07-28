import http from "k6/http";
import { check, sleep } from "k6";

export const options = {
    vus: 20,
    duration: "1m",
};

const BASE_URL = __ENV.BASE_URL || "http://localhost:8080";
const TOKEN = __ENV.TOKEN;

const titles = [
    "Buy groceries",
    "Read Spring Boot",
    "Learn Docker",
    "Finish Java Assignment",
    "Write Unit Test",
    "Implement JWT",
    "Complete API",
    "Deploy Application",
    "Study Redis",
    "Refactor Service"
];

const descriptions = [
    "Milk, eggs, bread",
    "Finish chapter 5",
    "Implement authentication",
    "Create REST API",
    "Review code changes",
    "Update documentation",
    "Fix pagination bug",
    "Optimize database query",
    "Prepare presentation",
    "Complete project milestone"
];

const statuses = [
    "PENDING",
    "IN_PROGRESS",
    "DONE"
];

function randomItem(arr) {
    return arr[Math.floor(Math.random() * arr.length)];
}

function randomDate() {
    const year = 2026 + Math.floor(Math.random() * 2);
    const month = String(Math.floor(Math.random() * 12) + 1).padStart(2, "0");
    const day = String(Math.floor(Math.random() * 28) + 1).padStart(2, "0");

    return `${year}-${month}-${day}`;
}

export default function () {

    const payload = JSON.stringify({
        title: `${randomItem(titles)} #${Math.floor(Math.random() * 100000)}`,
        description: randomItem(descriptions),
        status: randomItem(statuses),
        dueDate: randomDate()
    });

    const params = {
        headers: {
            "Content-Type": "application/json",
            "Authorization": `Bearer ${TOKEN}`,
        },
    };

    const res = http.post(
        `${BASE_URL}/tasks`,
        payload,
        params
    );

    if (res.status !== 201) {
        console.log("================================");
        console.log("Status :", res.status);
        console.log("Body   :", res.body);
        console.log("Payload:", payload);
        console.log("================================");
    }

    check(res, {
        "201 Created": (r) => r.status === 201,
    });

    sleep(1);
}