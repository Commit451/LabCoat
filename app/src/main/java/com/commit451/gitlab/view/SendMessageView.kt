package com.commit451.gitlab.view

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import com.commit451.addendum.themeAttrColor
import com.commit451.gitlab.R
import com.google.android.material.floatingactionbutton.FloatingActionButton

/**
 * View that show UI for sending a message
 */
class SendMessageView : LinearLayout {

    private val buttonAttach: ImageView
        get() = requireNotNull(findViewById<ImageView>(R.id.buttonAttach))

    private val textNote: EditText
        get() = requireNotNull(findViewById<EditText>(R.id.textNote))

    private val buttonSend: FloatingActionButton
        get() = requireNotNull(findViewById<FloatingActionButton>(R.id.buttonSend))

    var callback: Callback? = null

    constructor(context: Context) : super(context) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int, defStyleRes: Int) : super(context, attrs, defStyleAttr, defStyleRes) {
        init()
    }

    private fun init() {
        View.inflate(context, R.layout.view_send_message, this)
        orientation = HORIZONTAL
        setBackgroundColor(context.themeAttrColor(androidx.appcompat.R.attr.colorPrimary))
        elevation = resources.getDimensionPixelSize(R.dimen.toolbar_elevation).toFloat()
        buttonSend.setOnClickListener {
            callback?.onSendClicked(textNote.text.toString())
        }
        buttonAttach.setOnClickListener {
            callback?.onAttachmentClicked()
        }
    }

    fun clearText() {
        textNote.setText("")
    }

    fun appendText(text: CharSequence) {
        textNote.append(text)
    }

    interface Callback {
        fun onSendClicked(message: String)
        fun onAttachmentClicked()
    }
}
