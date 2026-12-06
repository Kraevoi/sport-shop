<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="title" value="Корзина"/>
<c:set var="nav" value="cart"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<h1>Корзина</h1>

<c:forEach var="w" items="${cartView.warnings}"><div class="notice warn"><c:out value="${w}"/></div></c:forEach>

<c:choose>
    <c:when test="${cartView.empty}">
        <section class="panel">
            <p>В корзине пока ничего нет.</p>
            <a href="${ctx}/catalog" class="btn primary">Перейти в каталог</a>
        </section>
    </c:when>
    <c:otherwise>
        <div class="cartlayout">
            <div class="tablewrap">
                <table class="table cart">
                    <thead>
                    <tr><th colspan="2">Товар</th><th>Цена</th><th>Количество</th><th class="right">Сумма</th><th></th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="l" items="${cartView.lines}">
                        <tr>
                            <td class="cartimg">
                                <a href="${ctx}/product?id=${l.product.id}">
                                    <c:set var="img" value="${l.product}"/>
                                    <%@ include file="/WEB-INF/jsp/fragments/image.jspf" %>
                                </a>
                            </td>
                            <td>
                                <a href="${ctx}/product?id=${l.product.id}"><strong><c:out value="${l.product.name}"/></strong></a>
                                <div class="muted"><c:out value="${l.product.brand}"/>, <c:out value="${l.product.color}"/>,
                                    размер <c:out value="${l.size == 'ONE' ? 'единый' : l.size}"/></div>
                            </td>
                            <td><fmt:formatNumber value="${l.product.price}" minFractionDigits="0" maxFractionDigits="2"/> ₽</td>
                            <td>
                                <form method="post" action="${ctx}/cart/update" class="inline qtyform">
                                    <input type="hidden" name="productId" value="${l.product.id}">
                                    <input type="hidden" name="size" value="<c:out value='${l.size}'/>">
                                    <input type="number" name="qty" min="1" max="${l.stock < 10 ? l.stock : 10}" value="${l.quantity}" aria-label="Количество">
                                    <button type="submit" class="btn small">Обновить</button>
                                </form>
                            </td>
                            <td class="right"><strong><fmt:formatNumber value="${l.lineTotal}" minFractionDigits="0" maxFractionDigits="2"/> ₽</strong></td>
                            <td class="right">
                                <form method="post" action="${ctx}/cart/remove" class="inline">
                                    <input type="hidden" name="productId" value="${l.product.id}">
                                    <input type="hidden" name="size" value="<c:out value='${l.size}'/>">
                                    <button type="submit" class="linkbtn dark">Удалить</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>

            <aside class="panel summary">
                <h2>Ваш заказ</h2>
                <dl class="facts">
                    <dt>Товаров</dt><dd>${cartView.count} шт.</dd>
                    <dt>Итого</dt><dd class="total"><fmt:formatNumber value="${cartView.total}" minFractionDigits="0" maxFractionDigits="2"/> ₽</dd>
                </dl>
                <a href="${ctx}/checkout" class="btn primary wide">Оформить заказ</a>
                <c:if test="${empty user}">
                    <p class="muted small">Заказ можно оформить без регистрации. Если вы <a href="${ctx}/login?next=/checkout">войдёте</a>,
                        данные подставятся автоматически, а заказ сохранится в истории.</p>
                </c:if>
                <a href="${ctx}/catalog" class="btn wide">Продолжить покупки</a>
            </aside>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
