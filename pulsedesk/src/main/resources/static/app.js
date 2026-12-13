const form = document.getElementById("comment-form");
const textInput = document.getElementById("comment-text");
const formError = document.getElementById("form-error");
const commentsTable = document.getElementById("comments");
const ticketsTable = document.getElementById("tickets");

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  formError.textContent = "";

  const response = await fetch("/comments", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ text: textInput.value }),
  });

  if (!response.ok) {
    formError.textContent = `Could not submit comment (status ${response.status})`;
    return;
  }

  textInput.value = "";
  refresh();
});

async function refresh() {
  const [comments, tickets] = await Promise.all([
    fetch("/comments").then((response) => response.json()),
    fetch("/tickets").then((response) => response.json()),
  ]);

  renderRows(
    commentsTable,
    comments.map((comment) => [
      comment.id,
      comment.text,
      comment.analysisStatus,
      comment.ticket ? comment.ticket.id : "-",
      formatDate(comment.createdAt),
    ]),
  );

  renderRows(
    ticketsTable,
    tickets.map((ticket) => [
      ticket.id,
      ticket.title,
      ticket.category,
      ticket.priority,
      ticket.summary,
      ticket.commentId,
    ]),
  );
}

function renderRows(table, rows) {
  table.replaceChildren(
    ...rows.map((values) => {
      const row = document.createElement("tr");
      for (const value of values) {
        const cell = document.createElement("td");
        cell.textContent = value;
        row.append(cell);
      }
      return row;
    }),
  );
}

function formatDate(isoDate) {
  return new Date(isoDate).toLocaleString();
}

const analysisEvents = new EventSource("/comments/events");
analysisEvents.addEventListener("analysis-finished", refresh);

refresh();
