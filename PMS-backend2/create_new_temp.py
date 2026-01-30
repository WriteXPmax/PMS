import os
import tempfile

#换一个换存
def create_new_temp():
    CURRENT_WORK_DIR = os.getcwd()
    CUSTOM_TEMP_DIR = os.path.join(CURRENT_WORK_DIR, "prophet_temp")
    if not os.path.exists(CUSTOM_TEMP_DIR):
        os.makedirs(CUSTOM_TEMP_DIR, exist_ok=True)
    tempfile.tempdir = CUSTOM_TEMP_DIR
    os.environ["TEMP"] = CUSTOM_TEMP_DIR
    os.environ["TMP"] = CUSTOM_TEMP_DIR
    os.environ["CMDSTANPY_TMPDIR"] = CUSTOM_TEMP_DIR
