<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="title" value="${product.name}"/>
<c:set var="nav" value="catalog"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<p class="crumbs"><a href="${ctx}/catalog">Каталог</a> /
    <a href="${ctx}/catalog?category=${product.categoryId}"><c:out value="${product.categoryName}"/></a></p>

<c:if test="${not product.active}"><div class="alert">Товар скрыт из каталога и виден только администратору.</div></c:if>

<div class="product">
    <div class="gallery">
        <c:set var="img" value="${product}"/>
        <%@ include file="/WEB-INF/jsp/fragments/image.jspf" %>
    </div>

    <section class="buy">
        <div class="brand"><c:out value="${product.brand}"/></div>
        <h1><c:out value="${product.name}"/></h1>
        <p class="color">Цвет: <strong><c:out value="${product.color}"/></strong></p>
        <p class="bigprice"><fmt:formatNumber value="${product.price}" minFractionDigits="0" maxFractionDigits="2"/> ₽</p>

        <c:if test="${not empty variants}">
            <div class="variants">
                <span class="muted">Другие цвета:</span>
                <c:forEach var="v" items="${variants}">
                    <a href="${ctx}/product?id=${v.id}"><c:out value="${v.color}"/></a>
                </c:forEach>
            </div>
        </c:if>

        <c:choose>
            <c:when test="${product.inStock}">
                <form method="post" action="${ctx}/cart/add" class="form">
                    <input type="hidden" name="productId" value="${product.id}">
                    <fieldset>
                        <legend>Размер</legend>
                        <div class="sizes">
                            <c:forEach var="s" items="${product.sizes}">
                                <label class="size ${s.available ? '' : 'off'}">
                                    <input type="radio" name="size" value="<c:out value='${s.size}'/>" ${s.available ? '' : 'disabled'}>
                                    <span>${s.size == 'ONE' ? 'Единый' : s.size}</span>
                                </label>
                            </c:forEach>
                        </div>
                        <span class="hint">Зачёркнутые размеры закончились.</span>
                    </fieldset>

                    <label for="qty">Количество</label>
                    <input id="qty" name="qty" type="number" min="1" max="10" value="1" class="qty">

                    <button type="submit" class="btn primary wide">Добавить в корзину</button>
                </form>
            </c:when>
            <c:otherwise>
                <p class="alert">Этого товара сейчас нет в наличии.</p>
            </c:otherwise>
        </c:choose>

        <c:if test="${not empty product.description}">
            <h2>Описание</h2>
            <p class="descr"><c:out value="${product.description}"/></p>
        </c:if>
    </section>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
