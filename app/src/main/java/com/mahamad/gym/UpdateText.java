package com.mahamad.gym;

import android.content.Context;

/**
 * The words the update row and box use for a failed check. He debugs this on his
 * own phone, so the line names the reason instead of shrugging.
 */
public final class UpdateText {

    private UpdateText() {}

    public static CharSequence failure(Context context) {
        switch (UpdateState.reason()) {
            case UpdateState.REASON_HTTP:
                return ArabicText.format(context, R.string.update_failed_http,
                        ArabicText.digits(UpdateState.detail()));
            case UpdateState.REASON_TIMEOUT:
                return ArabicText.format(context, R.string.update_failed_timeout);
            case UpdateState.REASON_DNS:
                return ArabicText.format(context, R.string.update_failed_dns);
            case UpdateState.REASON_UNREACHABLE:
                return ArabicText.format(context, R.string.update_failed_unreachable);
            case UpdateState.REASON_PARSE:
                return ArabicText.format(context, R.string.update_failed_parse);
            default:
                return ArabicText.format(context, R.string.update_failed_unknown);
        }
    }
}
