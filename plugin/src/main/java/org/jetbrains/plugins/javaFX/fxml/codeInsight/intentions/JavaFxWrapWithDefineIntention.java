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

import consulo.language.editor.FileModificationService;
import consulo.language.editor.inspection.FileModifier;
import consulo.language.editor.inspection.LocalQuickFix;
import consulo.language.editor.inspection.ProblemDescriptor;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.xml.language.psi.XmlElementFactory;
import consulo.xml.language.psi.XmlTag;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.jetbrains.plugins.javaFX.fxml.FxmlConstants;

/**
 * @author anna
 * @since 2013-04-01
 */
public class JavaFxWrapWithDefineIntention implements LocalQuickFix {
    private LocalizeValue myText = LocalizeValue.empty();

    @Override
    public LocalizeValue getName() {
        return myText;
    }

    private final XmlTag myTag;
    private final String myId;

    public JavaFxWrapWithDefineIntention(@Nonnull XmlTag tag, @Nonnull String id) {
        myTag = tag;
        myId = id;
        myText = LocalizeValue.localizeTODO("Wrap \"" + myId + "\" with fx:define");
    }

    @Override
    public boolean isAvailable(ProblemDescriptor descriptor) {
        PsiElement element = descriptor.getFile().findElementAt(descriptor.getOffset());
        return myTag.isValid();
    }

    @Override
    public void applyFix(Project project, ProblemDescriptor descriptor) {
        PsiElement element = descriptor.getFile().findElementAt(descriptor.getOffset());
        if (!FileModificationService.getInstance().preparePsiElementsForWrite(element)) {
            return;
        }
        final XmlTag tagFromText = XmlElementFactory.getInstance(project).createTagFromText("<" + FxmlConstants.FX_DEFINE + "/>");
        tagFromText.addSubTag(myTag, true);
        myTag.replace(tagFromText);
    }

    @Override
    public boolean startInWriteAction() {
        return true;
    }

    @Nullable
    @Override
    public FileModifier getFileModifierForPreview(@Nonnull PsiFile target) {
        return new JavaFxWrapWithDefineIntention(PsiTreeUtil.findSameElementInCopy(myTag, target), myId);
    }
}
