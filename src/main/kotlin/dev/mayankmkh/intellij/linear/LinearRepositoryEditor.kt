package dev.mayankmkh.intellij.linear

import com.intellij.openapi.project.Project
import com.intellij.tasks.config.BaseRepositoryEditor
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBLabel
import com.intellij.util.Consumer
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent
import javax.swing.JTextField

class LinearRepositoryEditor(
    project: Project,
    linearRepository: LinearRepository,
    changeListener: Consumer<in LinearRepository>,
) : BaseRepositoryEditor<LinearRepository>(project, linearRepository, changeListener) {
    private lateinit var myWorkspaceLabel: JBLabel
    private lateinit var myWorkspaceText: JTextField
    private lateinit var myCacheCheckBox: JBCheckBox

    init {
        myPasswordLabel.text = "API key:"
        myUsernameLabel.text = "Team ID:"

        myUrlLabel.isVisible = false
        myURLText.isVisible = false
        myShareUrlCheckBox.isVisible = false

        updateTestButton()

        val testUpdateListener =
            SimpleDocumentListener { e ->
                myRepository.password = String(myPasswordText.password)
                myRepository.username = myUserNameText.text
                updateTestButton()
            }
        myUserNameText.document.addDocumentListener(testUpdateListener)
        myPasswordText.document.addDocumentListener(testUpdateListener)
    }

    override fun createCustomPanel(): JComponent? {
        myWorkspaceLabel = JBLabel("Workspace ID:")
        myWorkspaceText = JTextField(myRepository.workspaceId)
        installListener(myWorkspaceText)

        myCacheCheckBox = JBCheckBox("Disable cache for issue queries", myRepository.disableCache)
        installListener(myCacheCheckBox)

        return FormBuilder.createFormBuilder()
            .addLabeledComponent(myWorkspaceLabel, myWorkspaceText)
            .addComponent(myCacheCheckBox)
            .panel
    }

    override fun apply() {
        myRepository.workspaceId = myWorkspaceText.text.trim()
        myRepository.disableCache = myCacheCheckBox.isSelected
        super.apply()
        updateTestButton()
    }

    private fun updateTestButton() {
        myTestButton.isEnabled = myRepository.isConfigured
    }
}
