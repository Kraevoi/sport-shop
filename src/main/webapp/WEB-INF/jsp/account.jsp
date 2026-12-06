<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="title" value="Кабинет покупателя"/>
<c:set var="nav" value="account"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<h1>Кабинет покупателя</h1>

<div class="cols">
    <div>
        <section class="panel">
            <h2>Личные данные</h2>
            <c:if test="${not empty errors}">
                <div class="alert"><ul><c:forEach var="e" items="${errors}"><li><c:out value="${e}"/></li></c:forEach></ul></div>
            </c:if>
            <form method="post" action="${ctx}/account/profile" class="form">
                <label for="fullName">ФИО</label>
                <input id="fullName" name="fullName" type="text" maxlength="150" value="<c:out value='${form.fullName}'/>" required>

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
                <button type="submit" class="btn primary">Сохранить</button>
            </form>
        </section>

        <section class="panel">
            <h2>Смена пароля</h2>
            <c:if test="${not empty passwordError}"><div class="alert"><c:out value="${passwordError}"/></div></c:if>
            <form method="post" action="${ctx}/account/password" class="form">
                <label for="current">Текущий пароль</label>
                <input id="current" name="current" type="password" autocomplete="current-password" required>
                <div class="row2">
                    <div>
                        <label for="password">Новый пароль</label>
                        <input id="password" name="password" type="password" minlength="6" autocomplete="new-password" required>
                    </div>
                    <div>
                        <label for="password2">Повторите пароль</label>
                        <input id="password2" name="password2" type="password" minlength="6" autocomplete="new-password" required>
                    </div>
                </div>
                <button type="submit" class="btn">Изменить пароль</button>
            </form>
        </section>
    </div>

    <section class="panel">
        <h2>История заказов</h2>
        <c:choose>
            <c:when test="${empty orders}">
                <p class="muted">Вы пока ничего не заказывали. <a href="${ctx}/catalog">Перейти в каталог</a>.</p>
            </c:when>
            <c:otherwise>
                <c:forEach var="o" items="${orders}">
                    <details class="order">
                        <summary>
                            <span>Заказ №${o.id} от <fmt:formatDate value="${o.createdAt}" pattern="dd.MM.yyyy"/></span>
                            <strong><fmt:formatNumber value="${o.total}" minFractionDigits="0" maxFractionDigits="2"/> ₽</strong>
                        </summary>
                        <table class="table compact">
                            <tbody>
                            <c:forEach var="i" items="${o.items}">
                                <tr>
                                    <td><c:out value="${i.productName}"/>, <c:out value="${i.size == 'ONE' ? 'единый' : i.size}"/></td>
                                    <td>${i.quantity} × <fmt:formatNumber value="${i.price}" minFractionDigits="0" maxFractionDigits="2"/> ₽</td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                        <p class="muted small">Статус: ${o.status == 'NEW' ? 'новый' : o.status}. Доставка:
                            <c:out value="${o.country}"/>, <c:out value="${o.city}"/>, <c:out value="${o.address}"/>.</p>
                    </details>
                </c:forEach>
                <p class="muted small">История заказов доступна только для просмотра.</p>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
