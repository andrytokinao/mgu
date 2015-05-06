/**
 * Created by Francois on 26/03/2015.
 */
(function ($) {
    $.CascadeSelectRow = function (jsonConfig, parent, child, element) {
        // get options for this operator selectbox
        var childOptions = child.find('option:not(.default)');

        // store them in child element, for later reuse
        child.data('options', childOptions);

        parent.change(function () {
            var childValue = child.val();
            // remove current options
            childOptions.remove();
            //window.console.info('[onChange / ' + this.id + '] val=' + this.value + ' / child.data("options").length=' + child.data('options').length);
            var fieldId = this.value;
            child.append(child.data('options').filter(function (index, element) {
                // display all ops if field is not filled-in
                if (typeof fieldId == 'undefined' || fieldId == "") {
                    return true;
                }
                var allowedOps = jsonConfig[fieldId];
                var consideredId = element.value;
                //window.console.info('[onChange/filter] field:' + fieldId + ' => allowedOps:[' + allowedOps + '] / contains ' + consideredId + ' ?');
                if (allowedOps) {
                    for (i = 0; i < allowedOps.length; i++) {
                        if (allowedOps[i] == consideredId) {
                            return true;
                        }
                    }
                }
                return false;
            })).change();
            if (typeof childValue != 'undefined' && childValue != "") {
                child.val(childValue);
            }
        });
        parent.change();
        parent.addClass("instrumented")
    };

    // Extend the Tapestry.Initializer.
    $.extend(Tapestry.Initializer, {
        cascadeSelectRow: function (jsonStr) {
            // association id_field => liste des id_operateurs possibles
            var jsonConfig = $.parseJSON(jsonStr);
            $("table tr").each(function() {
                var parent = $(this).find('.fieldSelector:not(.instrumented)');
                if (parent) {
                    var child = $(this).find('.opSelector');
                    if (child) {
                        $.CascadeSelectRow(jsonConfig, parent, child, $(this));
                    }
                }
            });
        }
    });
})(jQuery);
