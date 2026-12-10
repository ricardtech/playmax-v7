package com.studio.gpcpro.iptv.model;

import androidx.constraintlayout.widget.ConstraintLayout;
import com.google.gson.annotations.SerializedName;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: Category.kt */
/* JADX INFO: loaded from: classes3.dex */
public final /* data */ class Category {

    @SerializedName("category_id")
    private final String categoryId;

    @SerializedName("category_name")
    private final String categoryName;

    @SerializedName("parent_id")
    private final Integer parentId;

    public static /* synthetic */ Category copy$default(Category category, String str, String str2, Integer num, int i, Object obj) {
        if ((i & 1) != 0) {
            str = category.categoryId;
        }
        if ((i & 2) != 0) {
            str2 = category.categoryName;
        }
        if ((i & 4) != 0) {
            num = category.parentId;
        }
        return category.copy(str, str2, num);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getCategoryId() {
        return this.categoryId;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getCategoryName() {
        return this.categoryName;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final Integer getParentId() {
        return this.parentId;
    }

    public final Category copy(String categoryId, String categoryName, Integer parentId) {
        return new Category(categoryId, categoryName, parentId);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Category)) {
            return false;
        }
        Category category = (Category) other;
        return Intrinsics.areEqual(this.categoryId, category.categoryId) && Intrinsics.areEqual(this.categoryName, category.categoryName) && Intrinsics.areEqual(this.parentId, category.parentId);
    }

    public int hashCode() {
        String str = this.categoryId;
        int iHashCode = (str == null ? 0 : str.hashCode()) * 31;
        String str2 = this.categoryName;
        int iHashCode2 = (iHashCode + (str2 == null ? 0 : str2.hashCode())) * 31;
        Integer num = this.parentId;
        return iHashCode2 + (num != null ? num.hashCode() : 0);
    }

    public String toString() {
        return "Category(categoryId=" + this.categoryId + ", categoryName=" + this.categoryName + ", parentId=" + this.parentId + ")";
    }

    public Category(String str, String str2, Integer num) {
        this.categoryId = str;
        this.categoryName = str2;
        this.parentId = num;
    }



}
