const form = document.querySelector("#book-form");
const tableBody = document.querySelector("#books-table-body");
const status = document.querySelector("#status");
const error = document.querySelector("#error");

async function request(url, options = {}) {
    const response = await fetch(url, options);

    if (!response.ok) {
        throw new Error(`HTTP ${response.status}`);
    }

    return response.status === 204
        ? null
        : response.json();
}

function renderBooks(books) {
    tableBody.replaceChildren();

    for (const book of books) {
        const row = document.createElement("tr");

        row.dataset.testid = `book-row-${book.id}`;

        for (const value of [
            book.id,
            book.title,
            book.author,
            Number(book.price).toFixed(2)
        ]) {
            const cell = document.createElement("td");
            cell.textContent = value;
            row.appendChild(cell);
        }

        const actions = document.createElement("td");
        const deleteButton = document.createElement("button");

        deleteButton.textContent = "Delete";
        deleteButton.setAttribute(
            "aria-label",
            `Delete ${book.title}`
        );

        deleteButton.addEventListener("click", async () => {
            deleteButton.disabled = true;
            error.textContent = "";

            try {
                await request(`/books/${book.id}`, {
                    method: "DELETE"
                });

                await loadBooks();
                status.textContent = "Book deleted.";
            } catch (exception) {
                error.textContent = exception.message;
                deleteButton.disabled = false;
            }
        });

        actions.appendChild(deleteButton);
        row.appendChild(actions);
        tableBody.appendChild(row);
    }
}

async function loadBooks() {
    const books = await request("/books");
    renderBooks(books);
}

async function refreshBooks() {
    error.textContent = "";

    try {
        await loadBooks();
    } catch (exception) {
        error.textContent = exception.message;
    }
}

form.addEventListener("submit", async event => {
    event.preventDefault();

    const submitButton = form.querySelector("button");

    submitButton.disabled = true;
    status.textContent = "";
    error.textContent = "";

    const data = new FormData(form);

    try {
        await request("/books", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                title: data.get("title"),
                author: data.get("author"),
                price: Number(data.get("price"))
            })
        });

        form.reset();
        await loadBooks();

        status.textContent = "Book added.";
    } catch (exception) {
        error.textContent = exception.message;
    } finally {
        submitButton.disabled = false;
    }
});

document.querySelector("#refresh")
    .addEventListener("click", refreshBooks);

refreshBooks();
