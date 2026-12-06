package com.commit451.gitlab.dialog

import android.content.Context
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatDialog
import com.commit451.gitlab.R

class HttpLoginDialog(context: Context, realm: String, loginListener: LoginListener) : AppCompatDialog(context) {

    private val textMessage: TextView
        get() = requireNotNull(findViewById<TextView>(R.id.textMessage))

    private val textUsername: EditText
        get() = requireNotNull(findViewById<EditText>(R.id.textUsername))

    private val textPassword: EditText
        get() = requireNotNull(findViewById<EditText>(R.id.textPassword))

    private val buttonOk: Button
        get() = requireNotNull(findViewById<Button>(R.id.buttonOk))

    private val buttonCancel: Button
        get() = requireNotNull(findViewById<Button>(R.id.buttonCancel))

    init {
        setContentView(R.layout.dialog_http_login)

        textMessage.text = String.format(context.resources.getString(R.string.realm_message), realm)
        buttonOk.setOnClickListener {
            loginListener.onLogin(textUsername.text.toString(), textPassword.text.toString())
            dismiss()
        }
        buttonCancel.setOnClickListener {
            loginListener.onCancel()
            dismiss()
        }
        setTitle(R.string.login_activity)
    }

    interface LoginListener {
        fun onLogin(username: String, password: String)
        fun onCancel()
    }
}
