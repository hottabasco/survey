function handleClipboardCopy(xhr, status, args) {
    if (!args || !args.clipboardHtml) {
        return;
    }

    if (navigator.clipboard && window.ClipboardItem) {
        const htmlBlob = new Blob([args.clipboardHtml], { type: 'text/html' });
        const textBlob = new Blob([args.clipboardText], { type: 'text/plain' });
        const item = new ClipboardItem({
            'text/html': htmlBlob,
            'text/plain': textBlob
        });

        navigator.clipboard.write([item]).then(function() {
            PF('growlWidget').renderMessage({
                summary: 'Copied to Clipboard',
                detail: args.rowCount + ' survey record(s) ready to paste into LibreOffice Writer.',
                severity: 'info'
            });
        }).catch(function() {
            fallbackHtmlCopy(args.clipboardHtml, args.rowCount);
        });
    } else {
        fallbackHtmlCopy(args.clipboardHtml, args.rowCount);
    }
}

function fallbackHtmlCopy(htmlString, rowCount) {
    try {
        const container = document.createElement('div');
        container.style.position = 'fixed';
        container.style.left = '-9999px';
        container.style.top = '0';
        container.setAttribute('contenteditable', 'true');
        container.innerHTML = htmlString;
        document.body.appendChild(container);

        const range = document.createRange();
        range.selectNodeContents(container);
        const selection = window.getSelection();
        selection.removeAllRanges();
        selection.addRange(range);

        const ok = document.execCommand('copy');
        selection.removeAllRanges();
        document.body.removeChild(container);

        if (ok) {
            PF('growlWidget').renderMessage({
                summary: 'Copied to Clipboard',
                detail: rowCount + ' survey record(s) ready to paste into LibreOffice Writer.',
                severity: 'info'
            });
        } else {
            PF('growlWidget').renderMessage({
                summary: 'Copy Failed',
                detail: 'Browser blocked clipboard copy.',
                severity: 'error'
            });
        }
    } catch (e) {
        PF('growlWidget').renderMessage({
            summary: 'Copy Error',
            detail: e.message,
            severity: 'error'
        });
    }
}

