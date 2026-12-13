package org.jetbrains.plugins.javaFX.fxml;

import com.intellij.java.indexing.search.searches.ClassInheritorsSearch;
import com.intellij.java.language.psi.JavaPsiFacade;
import com.intellij.java.language.psi.PsiClass;
import consulo.language.psi.PsiElement;
import consulo.language.psi.scope.GlobalSearchScope;
import consulo.project.Project;
import consulo.util.collection.ArrayUtil;
import consulo.xml.descriptor.XmlElementDescriptor;
import consulo.xml.descriptor.XmlNSDescriptor;
import consulo.xml.language.Validator;
import consulo.xml.language.psi.XmlDocument;
import consulo.xml.language.psi.XmlFile;
import consulo.xml.language.psi.XmlTag;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.jetbrains.plugins.javaFX.fxml.descriptors.JavaFxClassBackedElementDescriptor;
import org.jetbrains.plugins.javaFX.fxml.descriptors.JavaFxDefaultPropertyElementDescriptor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author anna
 * @since 2013-01-09
 */
public class JavaFXNSDescriptor implements XmlNSDescriptor, Validator<XmlDocument> {
    private XmlFile myFile;

    @Nullable
    @Override
    public XmlElementDescriptor getElementDescriptor(@Nonnull XmlTag tag) {
        String name = tag.getName();

        if (tag.getName().equals(FxmlConstants.FX_ROOT)) {
            return new JavaFxDefaultPropertyElementDescriptor(name, tag);
        }
        XmlTag parentTag = tag.getParentTag();
        if (parentTag != null) {
            XmlElementDescriptor descriptor = parentTag.getDescriptor();
            if (descriptor != null) {
                return descriptor.getElementDescriptor(tag, parentTag);
            }
        }
        return new JavaFxClassBackedElementDescriptor(name, tag);
    }

    @Nonnull
    @Override
    public XmlElementDescriptor[] getRootElementsDescriptors(@Nullable XmlDocument document) {
        if (document != null) {
            Project project = document.getProject();
            PsiClass paneClass = JavaPsiFacade.getInstance(project)
                .findClass(JavaFxCommonClassNames.JAVAFX_SCENE_LAYOUT_PANE, GlobalSearchScope.allScope(project));
            if (paneClass != null) {
                List<XmlElementDescriptor> result = new ArrayList<>();
                ClassInheritorsSearch.search(paneClass).forEach(psiClass -> {
                    result.add(new JavaFxClassBackedElementDescriptor(psiClass.getName(), psiClass));
                    return true;
                });
                return result.toArray(XmlElementDescriptor[]::new);
            }
        }
        return XmlElementDescriptor.EMPTY_ARRAY;
    }

    @Nullable
    @Override
    public XmlFile getDescriptorFile() {
        return myFile;
    }

    public boolean isHierarhyEnabled() {
        return false;
    }

    @Override
    public PsiElement getDeclaration() {
        return myFile;
    }

    @Override
    public String getName(PsiElement context) {
        return null;
    }

    @Override
    public String getName() {
        return null;
    }

    @Override
    public void init(PsiElement element) {
        XmlDocument document = (XmlDocument) element;
        myFile = ((XmlFile) document.getContainingFile());
    }

    @Override
    public Object[] getDependences() {
        return ArrayUtil.EMPTY_OBJECT_ARRAY;
    }

    @Override
    public void validate(@Nonnull XmlDocument context, @Nonnull ValidationHost host) {
    }
}
