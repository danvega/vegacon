@param Integer status = 500
@param String error = "Something went wrong"
@template.layout.page(title = error + " · VegaCon", content = @`
<main class="wrap">
    <div class="page-head single">
        <div>
            <h1>${status == 404 ? "Page not found" : error}</h1>
            <p class="lede">@if(status == 404)There's nothing at this address.@elseThe server hit a problem (${status}).@endif <a href="/">Back to VegaCon</a></p>
        </div>
    </div>
    <div class="section"></div>
</main>
`)
