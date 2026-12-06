<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="title" value="Каталог"/>
<c:set var="nav" value="catalog"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="catalog">
    <aside class="filters">
        <form method="get" action="${ctx}/catalog" class="form">
            <h2>Поиск товаров</h2>

            <label for="q">Название</label>
            <input id="q" name="q" type="text" value="<c:out value='${filter.q}'/>">

            <label for="category">Категория</label>
            <select id="category" name="category">
                <option value="">Все категории</option>
                <c:forEach var="c" items="${categories}">
                    <option value="${c.id}" ${filter.categoryId == c.id ? 'selected' : ''}><c:out value="${c.name}"/></option>
                </c:forEach>
            </select>

            <label for="brand">Бренд</label>
            <select id="brand" name="brand">
                <option value="">Все бренды</option>
                <c:forEach var="b" items="${brands}">
                    <option value="<c:out value='${b}'/>" ${filter.brand == b ? 'selected' : ''}><c:out value="${b}"/></option>
                </c:forEach>
            </select>

            <div class="row2">
                <div>
                    <label for="size">Размер</label>
                    <select id="size" name="size">
                        <option value="">Любой</option>
                        <c:forEach var="s" items="${sizes}">
                            <option value="<c:out value='${s}'/>" ${filter.size == s ? 'selected' : ''}>${s == 'ONE' ? 'Единый' : s}</option>
                        </c:forEach>
                    </select>
                </div>
                <div>
                    <label for="color">Цвет</label>
                    <select id="color" name="color">
                        <option value="">Любой</option>
                        <c:forEach var="col" items="${colors}">
                            <option value="<c:out value='${col}'/>" ${filter.color == col ? 'selected' : ''}><c:out value="${col}"/></option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <label>Цена, ₽</label>
            <div class="row2">
                <input name="minPrice" type="number" min="0" step="1" placeholder="от" aria-label="Цена от" value="${filter.minPrice}">
                <input name="maxPrice" type="number" min="0" step="1" placeholder="до" aria-label="Цена до" value="${filter.maxPrice}">
            </div>

            <label for="sort">Сортировка</label>
            <select id="sort" name="sort">
                <option value="new" ${filter.sort == 'new' ? 'selected' : ''}>Сначала новые</option>
                <option value="price_asc" ${filter.sort == 'price_asc' ? 'selected' : ''}>Сначала дешевле</option>
                <option value="price_desc" ${filter.sort == 'price_desc' ? 'selected' : ''}>Сначала дороже</option>
                <option value="name" ${filter.sort == 'name' ? 'selected' : ''}>По названию</option>
            </select>

            <div class="btnrow">
                <button type="submit" class="btn primary">Применить</button>
                <c:if test="${filter.active}"><a href="${ctx}/catalog" class="btn">Сбросить</a></c:if>
            </div>
        </form>
    </aside>

    <section class="results">
        <div class="pagehead">
            <h1>Каталог</h1>
            <span class="muted">Найдено товаров: ${result.total}</span>
        </div>

        <c:choose>
            <c:when test="${empty result.items}">
                <div class="panel"><p>По заданным параметрам ничего не найдено. Попробуйте изменить условия поиска.</p></div>
            </c:when>
            <c:otherwise>
                <div class="grid">
                    <c:forEach var="p" items="${result.items}">
                        <a class="card" href="${ctx}/product?id=${p.id}">
                            <div class="thumb">
                                <c:set var="img" value="${p}"/>
                                <%@ include file="/WEB-INF/jsp/fragments/image.jspf" %>
                                <c:if test="${not p.inStock}"><span class="badge">Нет в наличии</span></c:if>
                            </div>
                            <div class="cardinfo">
                                <div class="brand"><c:out value="${p.brand}"/></div>
                                <div class="name"><c:out value="${p.name}"/></div>
                                <div class="color"><c:out value="${p.color}"/></div>
                                <div class="price"><fmt:formatNumber value="${p.price}" minFractionDigits="0" maxFractionDigits="2"/> ₽</div>
                            </div>
                        </a>
                    </c:forEach>
                </div>

                <c:if test="${result.pages > 1}">
                    <c:set var="base" value="${ctx}/catalog?${filter.queryString}${empty filter.queryString ? '' : '&'}page="/>
                    <nav class="pager" aria-label="Страницы">
                        <c:if test="${result.page > 1}"><a href="${base}${result.page - 1}">Назад</a></c:if>
                        <c:forEach var="i" begin="1" end="${result.pages}">
                            <a href="${base}${i}" class="${i == result.page ? 'cur' : ''}">${i}</a>
                        </c:forEach>
                        <c:if test="${result.page < result.pages}"><a href="${base}${result.page + 1}">Вперёд</a></c:if>
                    </nav>
                </c:if>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
