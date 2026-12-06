<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="title" value="${product.id == 0 ? 'Новый товар' : 'Изменение товара'}"/>
<c:set var="nav" value="admin"/>
<c:set var="sub" value="products"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>
<%@ include file="/WEB-INF/jsp/fragments/admin-nav.jspf" %>

<section class="panel wide-panel">
    <h1><c:out value="${title}"/></h1>
    <c:if test="${not empty errors}">
        <div class="alert"><ul><c:forEach var="e" items="${errors}"><li><c:out value="${e}"/></li></c:forEach></ul></div>
    </c:if>

    <form method="post" action="${ctx}/admin/products/save" enctype="multipart/form-data" class="form">
        <input type="hidden" name="id" value="${product.id}">

        <div class="row2">
            <div>
                <label for="name">Название</label>
                <input id="name" name="name" type="text" maxlength="150" value="<c:out value='${product.name}'/>" required>
            </div>
            <div>
                <label for="brand">Бренд</label>
                <input id="brand" name="brand" type="text" maxlength="80" list="brandlist" value="<c:out value='${product.brand}'/>" required>
                <datalist id="brandlist">
                    <c:forEach var="b" items="${brands}"><option value="<c:out value='${b}'/>"></c:forEach>
                </datalist>
            </div>
        </div>

        <div class="row3">
            <div>
                <label for="categoryId">Категория</label>
                <select id="categoryId" name="categoryId" required>
                    <option value="">Выберите…</option>
                    <c:forEach var="c" items="${categories}">
                        <option value="${c.id}" ${product.categoryId == c.id ? 'selected' : ''}><c:out value="${c.name}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div>
                <label for="color">Цвет</label>
                <input id="color" name="color" type="text" maxlength="40" value="<c:out value='${product.color}'/>" required>
            </div>
            <div>
                <label for="price">Цена, ₽</label>
                <input id="price" name="price" type="text" inputmode="decimal" value="<c:if test='${product.price != null && product.price.signum() > 0}'><fmt:formatNumber value='${product.price}' groupingUsed='false' minFractionDigits='0' maxFractionDigits='2'/></c:if>" required>
            </div>
        </div>

        <label for="description">Описание</label>
        <textarea id="description" name="description" rows="4" maxlength="2000"><c:out value="${product.description}"/></textarea>

        <fieldset>
            <legend>Размеры и остатки на складе</legend>
            <p class="hint">Заполните остаток для размеров, в которых товар продаётся (0 — размер есть, но закончился). Пустое поле — размер не предлагается.</p>
            <div class="sizegroup"><span class="gname">Одежда</span>
                <c:forEach var="s" items="${clothingSizes}">
                    <label class="stockcell"><span>${s}</span><input type="number" min="0" max="9999" name="stock_${s}" value="${stocks[s]}"></label>
                </c:forEach>
            </div>
            <div class="sizegroup"><span class="gname">Обувь</span>
                <c:forEach var="s" items="${shoeSizes}">
                    <label class="stockcell"><span>${s}</span><input type="number" min="0" max="9999" name="stock_${s}" value="${stocks[s]}"></label>
                </c:forEach>
            </div>
            <div class="sizegroup"><span class="gname">Аксессуары</span>
                <label class="stockcell"><span>Единый</span><input type="number" min="0" max="9999" name="stock_ONE" value="${stocks['ONE']}"></label>
            </div>
        </fieldset>

        <div class="row2">
            <div>
                <label for="image">Фотография (JPG, PNG, WEBP, GIF, до 5 МБ)</label>
                <input id="image" name="image" type="file" accept=".jpg,.jpeg,.png,.webp,.gif,image/*">
                <c:if test="${not empty product.imageUrl}">
                    <label class="choice"><input type="checkbox" name="removeImage" value="1"> Удалить текущую фотографию</label>
                </c:if>
            </div>
            <div>
                <c:if test="${not empty product.imageUrl}">
                    <span class="hint">Текущая фотография:</span>
                    <div class="preview"><img src="${ctx}${product.imageUrl}" alt=""></div>
                </c:if>
            </div>
        </div>

        <label class="choice"><input type="checkbox" name="active" value="1" ${product.active ? 'checked' : ''}> Показывать в каталоге</label>

        <div class="btnrow">
            <button type="submit" class="btn primary">Сохранить</button>
            <a href="${ctx}/admin/products" class="btn">Отмена</a>
        </div>
    </form>
</section>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
