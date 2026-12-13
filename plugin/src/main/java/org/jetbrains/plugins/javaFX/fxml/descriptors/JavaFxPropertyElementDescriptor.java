package org.jetbrains.plugins.javaFX.fxml.descriptors;

import com.intellij.java.indexing.search.searches.ClassInheritorsSearch;
import com.intellij.java.language.codeInsight.daemon.impl.analysis.JavaGenericsUtil;
import com.intellij.java.language.psi.CommonClassNames;
import com.intellij.java.language.psi.PsiClass;
import com.intellij.java.language.psi.PsiField;
import com.intellij.java.language.psi.PsiType;
import com.intellij.java.language.psi.util.InheritanceUtil;
import com.intellij.java.language.psi.util.PsiUtil;
import com.intellij.xml.impl.schema.AnyXmlAttributeDescriptor;
import consulo.annotation.access.RequiredReadAction;
import consulo.language.psi.PsiElement;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.project.Project;
import consulo.util.collection.ArrayUtil;
import consulo.util.lang.StringUtil;
import consulo.xml.descriptor.XmlAttributeDescriptor;
import consulo.xml.descriptor.XmlElementDescriptor;
import consulo.xml.descriptor.XmlElementsGroup;
import consulo.xml.descriptor.XmlNSDescriptor;
import consulo.xml.language.psi.XmlAttribute;
import consulo.xml.language.psi.XmlTag;
import jakarta.annotation.Nullable;
import org.jetbrains.plugins.javaFX.fxml.FxmlConstants;
import org.jetbrains.plugins.javaFX.fxml.JavaFxCommonClassNames;
import org.jetbrains.plugins.javaFX.fxml.JavaFxPsiUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * @author anna
 * @since 2013-01-10
 */
public class JavaFxPropertyElementDescriptor implements XmlElementDescriptor {
  private final PsiClass myPsiClass;
  private final String myName;
  private final boolean myStatic;

  public JavaFxPropertyElementDescriptor(PsiClass psiClass, String name, boolean isStatic) {
    myPsiClass = psiClass;
    myName = name;
    myStatic = isStatic;
  }

  public boolean isStatic() {
    return myStatic;
  }

  @Override
  public String getQualifiedName() {
    return getName();
  }

  @Override
  public String getDefaultName() {
    return getName();
  }

  @Override
  @RequiredReadAction
  public XmlElementDescriptor[] getElementsDescriptors(XmlTag context) {
    if (getDeclaration() instanceof PsiField field) {
      PsiType psiType = field.getType();
      List<XmlElementDescriptor> descriptors = new ArrayList<>();
      collectDescriptorsByCollection(psiType, field.getResolveScope(), descriptors, field.getProject());
      for (String name : FxmlConstants.FX_DEFAULT_ELEMENTS) {
        descriptors.add(new JavaFxDefaultPropertyElementDescriptor(name, null));
      }
      if (!descriptors.isEmpty()) return descriptors.toArray(new XmlElementDescriptor[descriptors.size()]);
    }
    return XmlElementDescriptor.EMPTY_ARRAY;
  }

  @RequiredReadAction
  public static void collectDescriptorsByCollection(PsiType psiType,
                                                    GlobalSearchScope resolveScope,
                                                    List<XmlElementDescriptor> descriptors,
                                                    Project project) {
    PsiType collectionItemType = JavaGenericsUtil.getCollectionItemType(psiType, resolveScope);
    if (collectionItemType != null) {
      PsiClass aClass = PsiUtil.resolveClassInType(collectionItemType);
      if (aClass != null) {
        ClassInheritorsSearch.search(aClass).forEach(thisClass -> {
          descriptors.add(new JavaFxClassBackedElementDescriptor(thisClass.getName(), thisClass));
          return true;
        });
        descriptors.add(new JavaFxClassBackedElementDescriptor(aClass.getName(), aClass));
      }
    } else if (InheritanceUtil.isInheritor(psiType, JavaFxCommonClassNames.JAVAFX_BEANS_PROPERTY)) {
      PsiType propertyType = JavaFxPsiUtil.getPropertyType(psiType, project);
      PsiClass aClass = PsiUtil.resolveClassInType(propertyType);
      if (aClass != null) {
        descriptors.add(new JavaFxClassBackedElementDescriptor(aClass.getName(), aClass));
      }
    }
  }

  @Nullable
  @Override
  public XmlElementDescriptor getElementDescriptor(XmlTag childTag, XmlTag contextTag) {
    String name = childTag.getName();
    if (FxmlConstants.FX_DEFAULT_ELEMENTS.contains(name)) {
      return new JavaFxDefaultPropertyElementDescriptor(name, childTag);
    }
    return new JavaFxClassBackedElementDescriptor(name, childTag);
  }

  @Override
  public XmlAttributeDescriptor[] getAttributesDescriptors(@Nullable XmlTag context) {
    return XmlAttributeDescriptor.EMPTY;
  }

  @Nullable
  @Override
  public XmlAttributeDescriptor getAttributeDescriptor(String attributeName, @Nullable XmlTag context) {
    if (getDeclaration() instanceof PsiField field) {
      PsiType type = field.getType();
      if (InheritanceUtil.isInheritor(type, CommonClassNames.JAVA_UTIL_MAP)) {
        return new AnyXmlAttributeDescriptor(attributeName);
      }
    }
    return null;
  }

  @Nullable
  @Override
  public XmlAttributeDescriptor getAttributeDescriptor(XmlAttribute attribute) {
    return getAttributeDescriptor(attribute.getName(), attribute.getParent());
  }

  @Override
  public XmlNSDescriptor getNSDescriptor() {
    return null;
  }

  @Nullable
  @Override
  public XmlElementsGroup getTopGroup() {
    return null;
  }

  @Override
  public int getContentType() {
    return CONTENT_TYPE_UNKNOWN;
  }

  @Nullable
  @Override
  public String getDefaultValue() {
    return null;
  }

  @Override
  public PsiElement getDeclaration() {
    if (myPsiClass == null) return null;
    PsiField field = myPsiClass.findFieldByName(myName, true);
    if (field != null) {
      return field;
    }
    return JavaFxPsiUtil.findPropertySetter(myName, myPsiClass);
  }

  @Override
  public String getName(PsiElement context) {
    return getName();
  }

  @Override
  public String getName() {
    if (myPsiClass != null && myStatic) {
      return StringUtil.getQualifiedName(myPsiClass.getName(), myName);
    }
    return myName;
  }

  @Override
  public void init(PsiElement element) {}

  @Override
  public Object[] getDependences() {
    return ArrayUtil.EMPTY_OBJECT_ARRAY;
  }
}
