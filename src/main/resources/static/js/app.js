const API_BASE = "/api/enrollments";

function formatLine(d) {
    return "学生ID：" + d.studentId + "，课程ID：" + d.courseId + "，课程名称：" + d.courseName;
}

function renderGrouped(data) {
    const el = document.getElementById("result");
    if (!data || typeof data !== "object") {
        el.innerHTML = "<p class='empty'>暂无数据</p>";
        return;
    }
    const order = ["公共课", "专业课", "选修课"];
    const keys = [...new Set([...order, ...Object.keys(data)])];
    let html = "";
    for (const k of keys) {
        const list = data[k];
        if (!list || list.length === 0) {
            continue;
        }
        html += "<div class='type-block'><h3>" + escapeHtml(k) + "（" + list.length + " 条）</h3><ul>";
        for (const item of list) {
            html += "<li>" + escapeHtml(formatLine(item)) + "</li>";
        }
        html += "</ul></div>";
    }
    if (!html) {
        el.innerHTML = "<p class='empty'>当前没有可展示的记录</p>";
        return;
    }
    el.innerHTML = html;
}

function escapeHtml(s) {
    return String(s)
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;");
}

async function postImport() {
    const csv = document.getElementById("csvInput").value;
    const status = document.getElementById("importStatus");
    const btn = document.getElementById("btnImport");
    status.textContent = "";
    btn.disabled = true;
    try {
        const res = await fetch(API_BASE + "/import", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ csv: csv })
        });
        if (!res.ok) {
            const t = await res.text();
            throw new Error(t || "导入失败 " + res.status);
        }
        const data = await res.json();
        renderGrouped(data);
        status.textContent = "导入完成";
    } catch (e) {
        document.getElementById("result").innerHTML =
            "<p class='error'>导入错误：" + escapeHtml(e.message) + "</p>";
        status.textContent = "";
    } finally {
        btn.disabled = false;
    }
}

async function getSearch(q) {
    const status = document.getElementById("importStatus");
    status.textContent = "";
    try {
        const url = q ? (API_BASE + "?q=" + encodeURIComponent(q)) : API_BASE;
        const res = await fetch(url);
        if (!res.ok) {
            throw new Error("检索失败 " + res.status);
        }
        const data = await res.json();
        renderGrouped(data);
    } catch (e) {
        document.getElementById("result").innerHTML =
            "<p class='error'>" + escapeHtml(e.message) + "</p>";
    }
}

document.getElementById("btnImport").addEventListener("click", postImport);
document.getElementById("btnSearch").addEventListener("click", () => {
    getSearch(document.getElementById("searchQ").value.trim());
});
document.getElementById("btnListAll").addEventListener("click", () => {
    document.getElementById("searchQ").value = "";
    getSearch("");
});
