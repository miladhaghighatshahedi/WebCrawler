let csrfToken = $('#_csrf').attr('content');
let csrfHeader = $('#_csrf_header').attr('content');


$(document).delegate("#save-product-page-btn",'click',function (){
    event.preventDefault();

    var domain = {};
    domain["url"]     = $('#domainInput-1').val();

    $.ajax({
        type: "POST",
        contentType: "application/json; charset=UTF-8",
        url: "/domain/save/productPage",
        data: JSON.stringify(domain),
        dataType: 'json',
        cache: false,
        success: function(response) {
            $("#clear").click();
        },
        error: function(responses) {
        }
    });
});

$(document).delegate("#save-non-product-page-btn",'click',function (){
    event.preventDefault();

    var domain = {};
    domain["url"]     = $('#domainInput-2').val();

    $.ajax({
        type: "POST",
        contentType: "application/json; charset=UTF-8",
        url: "/domain/save/nonProductPage",
        data: JSON.stringify(domain),
        dataType: 'json',
        cache: false,
        success: function(response) {
            $("#clear").click();
            alert("clicked");
        },
        error: function(responses) {
        }
    });
});

$(document).delegate("#save-category-page-btn",'click',function (){
    event.preventDefault();

    var domain = {};
    domain["url"]     = $('#url').val();

    $.ajax({
        type: "POST",
        contentType: "application/json; charset=UTF-8",
        url: "/domain/save/categoryPage",
        data: JSON.stringify(domain),
        dataType: 'json',
        cache: false,
        success: function(response) {
            $("#clear").click();
            alert("clicked");
        },
        error: function(responses) {
        }
    });
});

$(document).delegate("#update-url-btn",'click',function (){
    event.preventDefault();

    let id = $('#update-id');

    var domain = {};
    domain["id"]     = id;
    domain["url"]     = $('#update-url').val();

    $.ajax({
        type: "PUT",
        contentType: "application/json; charset=UTF-8",
        url: "/domain/update/"+id,
        data: JSON.stringify(domain),
        dataType: 'json',
        cache: false,
        success: function(response) {
            $("#clear").click();
            alert("clicked");
        },
        error: function(responses) {
        }
    });
});

$(document).delegate("#clear",'click',function (){
    $('input').val('');
});