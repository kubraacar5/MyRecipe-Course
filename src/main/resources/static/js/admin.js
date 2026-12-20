const dialog = document.getElementById('itemDialog');
const $form = $('#itemForm');
// Kategori ve mutfak için aynı pencereyi kullanıyoruz.
$(document).on('click', '.add-item, .edit-item', function () {
    const $section = $(this).closest('.options');
    const id = $(this).data('id');
    $form.attr('action', $section.data('url'));
    $form.find('[name=id]').val(id || '');
    $form.find('[name=name]').val(id ? $(this).text() : '');
    $form.find('.error').empty();
    $('#itemTitle').text($section.data('label') + (id ? ' düzenle' : ' ekle'));
    $('#deleteItem').toggle(Boolean(id));
    dialog.showModal();
});
$('#cancelItem').on('click', function () {
    dialog.close();
});
$(document).on('submit', '#itemForm, .assign', function (event) {
    event.preventDefault();
    sendForm($(this), this.action, false);
});
$('#deleteItem').on('click', function () {
    if (confirm('Bu kaydı silmek istediğine emin misin?')) {
        const id = $form.find('[name=id]').val();
        sendForm($form, $form.attr('action') + '/' + id + '/delete', true);
    }
});

function sendForm($currentForm, url, deleting) {
    const inDialog = $currentForm.is('#itemForm');
    const $error = inDialog ? $form.find('.error') : $('#message');
    const $buttons = $currentForm.find('button');
    $buttons.prop('disabled', true);
    $error.empty();
    // serialize() formdaki CSRF alanını da gönderir.
    $.post(url, $currentForm.serialize(), null, 'json')
        .done(function () {
            if (inDialog) {
                dialog.close();
            }
            const message = deleting ? 'Kayıt silindi.' : 'Değişiklikler kaydedildi.';
            $('#message').attr('class', 'status-message').text(message);
            $('#adminData').load('/admin/users #adminData > *', function (_, status) {
                if (status === 'error' || !this.children.length) {
                    window.location.reload();
                }
            });
        })
        .fail(function (xhr) {
            let message = 'İşlem yapılamadı. Sayfayı yenileyip tekrar deneyin.';
            if (inDialog && xhr.status === 409) {
                message = deleting ? 'Bu kayıt bir tarifte kullanıldığı için silinemez.' :
                    'Bu ad zaten kullanılıyor.';
            } else if (inDialog && xhr.status === 400) {
                message = '1 ile 40 karakter arasında bir ad girin.';
            }
            $error.attr('class', 'error').text(message);
        })
        .always(function () {
            $buttons.prop('disabled', false);
        });
}
