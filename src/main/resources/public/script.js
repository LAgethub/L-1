document.addEventListener('DOMContentLoaded', () => {
    const entryForm = document.getElementById('entry-form');
    const entriesContainer = document.getElementById('entries');

    const fetchEntries = async () => {
        const response = await fetch('/entries');
        const entries = await response.json();
        entriesContainer.innerHTML = '';
        entries.forEach(entry => {
            const entryElement = document.createElement('div');
            entryElement.classList.add('entry');
            entryElement.innerHTML = `
                <h3>${entry.date}</h3>
                <p>${entry.content}</p>
            `;
            entriesContainer.appendChild(entryElement);
        });
    };

    entryForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const date = document.getElementById('entry-date').value;
        const content = document.getElementById('entry-content').value;
        const response = await fetch('/entries', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ date, content }),
        });
        if (response.ok) {
            fetchEntries();
            entryForm.reset();
        }
    });

    fetchEntries();
});
