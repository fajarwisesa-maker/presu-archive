package com.example.nextbatch.util;

import android.content.Context;

import com.example.nextbatch.R;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;

/** Turns Firebase exceptions into short messages a student can understand. */
public final class FirebaseErrors {

    private FirebaseErrors() {
    }

    public static String message(Context context, Exception e) {
        if (e instanceof FirebaseNetworkException) {
            return context.getString(R.string.error_network);
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException
                || e instanceof FirebaseAuthInvalidUserException) {
            return context.getString(R.string.error_login_failed);
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return context.getString(R.string.error_email_used);
        }
        String detail = e == null || e.getMessage() == null ? "unknown error" : e.getMessage();
        return context.getString(R.string.error_generic, detail);
    }
}
