async function copyQuotesToClipboard() {
    const hiddenInput = document.getElementById('quotesTableForm:clipboardHtml');
    const htmlContent = hiddenInput ? hiddenInput.value : '';

    if (!htmlContent || htmlContent.trim() === '') {
        alert('No quotes available to copy.');
        return;
    }

    const tempDiv = document.createElement('div');
    tempDiv.innerHTML = htmlContent;
    const plainText = tempDiv.innerText || tempDiv.textContent || '';

    // 1. Try modern Clipboard API first (works on localhost and HTTPS)
    if (navigator.clipboard && window.ClipboardItem) {
        try {
            const htmlBlob = new Blob([htmlContent], { type: 'text/html' });
            const textBlob = new Blob([plainText], { type: 'text/plain' });
            const clipboardItem = new ClipboardItem({
                'text/html': htmlBlob,
                'text/plain': textBlob
            });
            await navigator.clipboard.write([clipboardItem]);
            alert('Quotes copied! You can now paste directly into LibreOffice Writer (Ctrl+V).');
            return;
        } catch (err) {
            console.warn('Async Clipboard API unavailable, using fallback:', err);
        }
    }

    // 2. Fallback for plain HTTP (LAN IP / hostname) that preserves rich HTML formatting
    const container = document.createElement('div');
    container.innerHTML = htmlContent;
    container.style.position = 'fixed';
    container.style.left = '-9999px';
    container.style.top = '0';
    container.style.backgroundColor = '#ffffff';
    container.style.color = '#000000';
    document.body.appendChild(container);

    try {
        const selection = window.getSelection();
        const range = document.createRange();
        range.selectNodeContents(container);
        selection.removeAllRanges();
        selection.addRange(range);

        const success = document.execCommand('copy');
        selection.removeAllRanges();

        if (success) {
            alert('Quotes copied! You can now paste directly into LibreOffice Writer (Ctrl+V).');
        } else {
            alert('Copy command was blocked by the browser.');
        }
    } catch (fallbackErr) {
        console.error('Fallback clipboard copy failed:', fallbackErr);
        alert('Failed to copy quotes to clipboard.');
    } finally {
        document.body.removeChild(container);
    }
}

