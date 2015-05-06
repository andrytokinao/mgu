var LnkWcbSite = LnkWcbSite || {};
LnkWcbSite.jQuery = jQuery.noConflict(true);
(function () {
    function setupFunction() {
        try {
            /* ********** ANIMATION DU LOGO ********** */
            LnkWcbSite.jQuery('#logo').animate({
                left: '+=360'
            }, 2000, function () {
                // Animation complete.
            });

            LnkWcbSite.jQuery('.btnActionAdd').append('Ajouter');
            /* ********** FIN ANIMATION DU LOGO ********** */
        }
        catch (exc) {
            alert("Erreur");
        }
    }

    try {
        LnkWcbSite.jQuery(setupFunction);
    } catch (ignoredExc) {
    }
})();
