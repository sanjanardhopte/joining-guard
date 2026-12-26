
const $ = (id) => document.getElementById(id);

async function api(path, method = "GET", body) {
  const res = await fetch("/api" + path, {
    method,
    headers: { "Content-Type": "application/json" },
    body: body && JSON.stringify(body),
  });

  if (!res.ok) {
    const error = await res.json().catch(() => ({}));
    alert(error.message || `Request failed (${res.status})`);
    throw new Error(path);
  }

  return res.json();
}

// textContent keeps candidate text from running as HTML
function item(list, text, label, action) {
  const li = document.createElement("li");
  li.textContent = text;

  if (label) {
    const button = document.createElement("button");
    button.textContent = label;
    button.onclick = action;
    li.append(button);
  }

  $(list).append(li);
}

async function refresh() {
  const [alerts, placements] = await Promise.all([
    api("/risks"),
    api("/placements"),
  ]);

  $("alerts").replaceChildren();
  $("placements").replaceChildren();
  $("checkins").replaceChildren();

  alerts.forEach((a) =>
    item(
      "alerts",
      `#${a.placementId} ${a.level}: ${a.candidate}. ${a.reason} ("${a.reply}")`
    )
  );

  placements.forEach((p) =>
    item(
      "placements",
      `#${p.id} ${p.candidateName}, ${p.jobTitle}, ${p.status}`,
      "Check-ins",
      () => showCheckIns(p.id)
    )
  );
}

async function showCheckIns(id) {
  const checkIns = await api(`/placements/${id}/check-ins`);

  $("checkins").replaceChildren();

  checkIns.forEach((c) =>
    item(
      "checkins",
      `${c.stage}, ${c.scheduledDate}, ${c.status}`,
      c.status === "SENT" && "Add reply",
      () => addReply(c.id)
    )
  );
}

async function addReply(id) {
  const text = prompt("Candidate reply (demo data only)");
  if (!text) return;

  await api(`/check-ins/${id}/reply`, "POST", { text });
  refresh();
}

$("form").onsubmit = async (e) => {
  e.preventDefault();

  const data = Object.fromEntries(new FormData(e.target));
  data.consentGiven = e.target.consentGiven.checked;

  await api("/placements", "POST", data);
  e.target.reset();
  refresh();
};

$("run").onclick = async () => {
  if (!$("runDate").value) return alert("Pick a date");

  await api(`/check-ins/run?date=${$("runDate").value}`, "POST");
  refresh();
};

refresh();
