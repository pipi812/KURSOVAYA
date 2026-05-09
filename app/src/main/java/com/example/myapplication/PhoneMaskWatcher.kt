import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText

class PhoneMaskWatcher(private val editText: EditText) : TextWatcher {
    private var isUpdating = false
    private val mask = "+7 (###) ###-##-##"

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

    override fun afterTextChanged(s: Editable?) {
        if (isUpdating) return
        isUpdating = true

        val str = s.toString().replace(Regex("[^\\d]"), "")
        val formatted = StringBuilder()

        var i = 0
        // Пропускаем первую цифру, если это 7 или 8, так как +7 уже в маске
        val startIndex = if (str.startsWith("7") || str.startsWith("8")) 1 else 0
        var strIndex = startIndex

        for (m in mask.toCharArray()) {
            if (m != '#') {
                formatted.append(m)
                continue
            }
            if (strIndex < str.length) {
                formatted.append(str[strIndex])
                strIndex++
            } else {
                break
            }
        }

        editText.setText(formatted.toString())
        editText.setSelection(formatted.length)
        isUpdating = false
    }
}
