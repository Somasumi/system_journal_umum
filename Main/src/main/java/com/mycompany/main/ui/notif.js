    const params = new URLSearchParams(window.location.search);

    if (params.get("saved") === "1") {
        alert("Transaction successfully saved!");
        window.history.replaceState(
            {},
            document.title,
            window.location.pathname
        );
    }
