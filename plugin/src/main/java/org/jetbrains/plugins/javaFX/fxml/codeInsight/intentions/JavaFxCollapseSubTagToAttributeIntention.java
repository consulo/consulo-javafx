/*
 * Copyright 2000-2013 JetBrains s.r.o.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jetbrains.plugins.javaFX.fxml.codeInsight.intentions;

import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.editor.FileModificationService;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.util.lang.StringUtil;
import consulo.xml.language.XMLLanguage;
import consulo.xml.language.XmlFileType;
import consulo.xml.language.psi.*;
import org.jetbrains.plugins.javaFX.fxml.FxmlConstants;
import org.jetbrains.plugins.javaFX.fxml.descriptors.JavaFxClassBackedElementDescriptor;
import org.jetbrains.plugins.javaFX.fxml.descriptors.JavaFxPropertyElementDescriptor;
import org.jetbrains.plugins.javaFX.localize.JavaFXLocalize;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * @author anna
 * @since 2013-02-22
 */
@ExtensionImpl
public class JavaFxCollapseSubTagToAttributeIntention extends ElementIntentionTool {
    @Override
    public String getId() {
        return "javafx.collapse.sub.tag.to.attribute";
    }

    @Override
    public Language getLanguage() {
        return XMLLanguage.INSTANCE;
    }

    @Override
    public LocalizeValue[] getGroupPath() {
        return new LocalizeValue[]{JavaFXLocalize.intentionGroupJavafx()};
    }

    @Override
    public LocalizeValue getDescription() {
        return JavaFXLocalize.intentionJavaFxCollapseSubTagToAttributeDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            XmlFileType.INSTANCE,
            JavaFXLocalize.intentionJavaFxCollapseSubTagToAttributeBefore(),
            JavaFXLocalize.intentionJavaFxCollapseSubTagToAttributeAfter()
        ));
    }

    @Override
    public LocalizeValue getName() {
        return LocalizeValue.localizeTODO("Collapse tag to attribute");
    }

    @Override
    protected void applyFix(IntentionContext context, PsiElement element) {
        Project project = context.project();
        if (!FileModificationService.getInstance().preparePsiElementsForWrite(element)) {
            return;
        }
        final XmlTag tag = (XmlTag) element.getParent();
        final String value;
        if (tag.getSubTags().length == 0) {
            value = tag.getValue().getText().trim();
        }
        else {
            value = StringUtil.join(tag.getSubTags(), childTag -> {
                final XmlAttribute valueAttr = childTag.getAttribute(FxmlConstants.FX_VALUE);
                if (valueAttr != null) {
                    return valueAttr.getValue();
                }
                return "";
            }, ", ");
        }
        final XmlAttribute attribute = XmlElementFactory.getInstance(project).createXmlAttribute(tag.getName(), value);
        final XmlTag parentTag = tag.getParentTag();
        parentTag.add(attribute);
        tag.delete();
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement element) {
        if (element instanceof XmlToken && ((XmlToken) element).getTokenType() == XmlTokenType.XML_NAME && element.getParent() instanceof XmlTag) {
            final XmlTag tag = (XmlTag) element.getParent();
            for (XmlTag xmlTag : tag.getSubTags()) {
                if (xmlTag.getAttribute(FxmlConstants.FX_VALUE) == null) {
                    return null;
                }
            }
            final XmlTag parentTag = tag.getParentTag();
            if (parentTag != null &&
                tag.getDescriptor() instanceof JavaFxPropertyElementDescriptor &&
                parentTag.getDescriptor() instanceof JavaFxClassBackedElementDescriptor) {

                return LocalizeValue.localizeTODO("Collapse tag '" + tag.getName() + "' to attribute");
            }
        }
        return null;
    }
}
