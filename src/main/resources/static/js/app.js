$(function () {
    function setCsrfHeader(xhr) {
        xhr.setRequestHeader($('#csrfHeader').val(), $('#csrfToken').val());
    }

    function filterRecipes() {
        const $cards = $('.recipe-card');
        const searchText = ($('#search').val() || '').toLocaleLowerCase('tr-TR').trim();
        const selectedCategory = $('#category').val();
        const selectedCuisine = $('#cuisine').val();
        let visibleCount = 0;

        $cards.each(function () {
            const $card = $(this);
            const title = ($card.attr('data-title') || '').toLocaleLowerCase('tr-TR');
            const matchesCategory =
                !selectedCategory || $card.attr('data-category') === selectedCategory;
            const matchesCuisine =
                !selectedCuisine || $card.attr('data-cuisine') === selectedCuisine;
            const isVisible = title.includes(searchText) && matchesCategory && matchesCuisine;

            $card.toggle(isVisible);
            if (isVisible) {
                visibleCount++;
            }
        });

        $('#count').text($cards.length ? visibleCount + ' tarif' : '');
        $('#emptyFavorites').prop('hidden', $cards.length > 0);

        const noResults = document.getElementById('noResults');
        noResults?.toggleAttribute('hidden', visibleCount !== 0 || $cards.length === 0);
    }

    $('#search').on('input', filterRecipes);
    $('#category, #cuisine').on('change', filterRecipes);

    if ($('.recipe-list').length) {
        filterRecipes();
    }

    $('.favorite-button').on('click', function () {
        const $button = $(this);
        const add = $button.attr('aria-pressed') !== 'true';

        $button.prop('disabled', true);

        $.ajax({
            url: '/api/recipes/' + $button.data('id') + '/favorite',
            method: 'POST',
            data: {
                favorite: add
            },
            dataType: 'json',
            beforeSend: setCsrfHeader,
            success: function (result) {
                $button.attr('aria-pressed', String(result.favorite));
                $button.attr('title', result.favorite ? 'Favorilerden çıkar' : 'Favorilere ekle');

                if (!result.favorite && $('.recipe-list').data('section') === 'favorites') {
                    $button.closest('.recipe-card').remove();
                    filterRecipes();
                }
            },
            error: function () {
                alert('Favori güncellenemedi. Lütfen tekrar deneyin.');
            },
            complete: function () {
                $button.prop('disabled', false);
            }
        });
    });

    $('#deleteRecipe').on('click', function () {
        if (!confirm('Bu tarifi silmek istediğine emin misin?')) {
            return;
        }

        const recipeId = $(this).data('id');
        $.ajax({
            url: '/api/recipes/' + recipeId + '/delete',
            method: 'POST',
            beforeSend: setCsrfHeader,
            success: function () {
                window.location.href = '/recipes';
            },
            error: function () {
                alert('Silme işlemi başarısız. Lütfen tekrar deneyin.');
            }
        });
    });
});
