<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="title" value="Оформление заказа"/>
<c:set var="nav" value="cart"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<h1>Оформление заказа</h1>
<c:if test="${not empty errors}">
    <div class="alert"><ul><c:forEach var="e" items="${errors}"><li><c:out value="${e}"/></li></c:forEach></ul></div>
</c:if>

<div class="cartlayout">
    <section class="panel">
        <h2>Данные получателя</h2>
        <form method="post" action="${ctx}/checkout" class="form">
            <label for="customerName">ФИО</label>
            <input id="customerName" name="customerName" type="text" maxlength="150" value="<c:out value='${form.customerName}'/>" required>

            <div class="row2">
                <div>
                    <label for="phone">Контактный телефон</label>
                    <input id="phone" name="phone" type="tel" maxlength="25" value="<c:out value='${form.phone}'/>" required>
                </div>
                <div>
                    <label for="email">E-mail</label>
                    <input id="email" name="email" type="email" maxlength="150" value="<c:out value='${form.email}'/>" required>
                </div>
            </div>

            <div class="row2">
                <div>
                    <label for="country">Страна</label>
                    <input id="country" name="country" type="text" maxlength="100" value="<c:out value='${form.country}'/>" required>
                </div>
                <div>
                    <label for="city">Город</label>
                    <input id="city" name="city" type="text" maxlength="100" value="<c:out value='${form.city}'/>" required>
                </div>
            </div>

            <label for="address">Адрес доставки</label>
            <input id="address" name="address" type="text" maxlength="250" placeholder="Улица, дом, квартира" value="<c:out value='${form.address}'/>" required>

            <div class="btnrow">
                <button type="submit" class="btn primary">Подтвердить заказ</button>
                <a href="${ctx}/cart" class="btn">Вернуться в корзину</a>
            </div>
        </form>
    </section>

    <aside class="panel summary">
        <h2>Состав заказа</h2>
        <ul class="lines">
            <c:forEach var="l" items="${cartView.lines}">
                <li>
                    <span><c:out value="${l.product.name}"/>, <c:out value="${l.size == 'ONE' ? 'единый' : l.size}"/> × ${l.quantity}</span>
                    <strong><fmt:formatNumber value="${l.lineTotal}" minFractionDigits="0" maxFractionDigits="2"/> ₽</strong>
                </li>
            </c:forEach>
        </ul>
        <dl class="facts">
            <dt>Итого</dt><dd class="total"><fmt:formatNumber value="${cartView.total}" minFractionDigits="0" maxFractionDigits="2"/> ₽</dd>
        </dl>
        <p class="muted small">Оплата при получении.</p>
    </aside>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
