// A little JavaScript: confirmation dialogs + simple client-side time validation.
document.addEventListener('DOMContentLoaded', function () {

    // <form data-confirm="Are you sure?"> asks before submitting
    var confirmForms = document.querySelectorAll('form[data-confirm]');
    for (var i = 0; i < confirmForms.length; i++) {
        confirmForms[i].addEventListener('submit', function (e) {
            if (!window.confirm(this.getAttribute('data-confirm'))) {
                e.preventDefault();
            }
        });
    }

    // <form class="time-check"> makes sure end time is after start time and date is not in the past
    var timeForms = document.querySelectorAll('form.time-check');
    for (var j = 0; j < timeForms.length; j++) {
        var form = timeForms[j];
        var dateInput = form.querySelector('input[name=date]');
        if (dateInput) {
            var t = new Date();
            var month = ('0' + (t.getMonth() + 1)).slice(-2);
            var day = ('0' + t.getDate()).slice(-2);
            dateInput.min = t.getFullYear() + '-' + month + '-' + day;
        }
        form.addEventListener('submit', function (e) {
            var start = this.querySelector('input[name=start]').value;
            var end = this.querySelector('input[name=end]').value;
            if (start && end && end <= start) {
                alert('End time must be after start time.');
                e.preventDefault();
            }
        });
    }
});

// Payment page: only show the card fields when "Credit/Debit Card" is selected.
document.addEventListener('DOMContentLoaded', function () {
    var method = document.getElementById('payMethod');
    var card = document.getElementById('cardFields');
    if (!method || !card) { return; }
    function toggle() {
        var isCard = method.selectedIndex === 0;
        card.style.display = isCard ? '' : 'none';
        var inputs = card.getElementsByTagName('input');
        for (var i = 0; i < inputs.length; i++) { inputs[i].required = isCard; }
    }
    method.addEventListener('change', toggle);
    toggle();
});
